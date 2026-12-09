package com.senamora.service;

import com.senamora.exception.ApiExcecao;
import com.senamora.Entitys.Interesse;
import com.senamora.Entitys.Preferencia;
import com.senamora.Entitys.Usuario;
import com.senamora.repository.CombinacaoRepository;
import com.senamora.repository.CurtidaRepository;
import com.senamora.repository.InteresseRepository;
import com.senamora.repository.PreferenciaRepository;
import com.senamora.repository.UsuarioRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;

@Service
public class UsuarioService {

    private static final int IDADE_MINIMA = 18;
    private static final String REGEX_EMAIL = "^[A-Za-z0-9._%+-]+@[A-Za-z0-9-]+(\\.[A-Za-z0-9-]+)+$";

    @Autowired
    private UsuarioRepository usuarioRepository;

    @Autowired
    private PreferenciaRepository preferenciaRepository;

    @Autowired
    private InteresseRepository interesseRepository;

    @Autowired
    private CurtidaRepository curtidaRepository;

    @Autowired
    private CombinacaoRepository combinacaoRepository;

    @Autowired
    private AutenticacaoService autenticacaoService;

    @Value("${app.upload-dir}")
    private String pastaUploads;

    private boolean estaVazio(String texto) {
        return texto == null || texto.trim().isEmpty();
    }

    private ApiExcecao requisicaoInvalida(String mensagem) {
        return new ApiExcecao(HttpStatus.BAD_REQUEST, mensagem);
    }

    public Usuario buscarUsuario(Long id) {
        Usuario usuario = usuarioRepository.findById(id).orElse(null);
        if (usuario == null) {
            throw new ApiExcecao(HttpStatus.NOT_FOUND, "Usuário não encontrado.");
        }
        return usuario;
    }

    private String validarGenero(String valor, boolean permitirTodos) {
        String genero = "";
        if (valor != null) {
            genero = valor.trim().toUpperCase();
        }
        if (genero.equals("MASCULINO") || genero.equals("FEMININO") || genero.equals("OUTRO")) {
            return genero;
        }
        if (permitirTodos && genero.equals("TODOS")) {
            return genero;
        }
        if (permitirTodos) {
            throw requisicaoInvalida("Gênero inválido (MASCULINO, FEMININO, OUTRO ou TODOS).");
        }
        throw requisicaoInvalida("Gênero inválido (MASCULINO, FEMININO ou OUTRO).");
    }

    private Preferencia buscarOuCriarPreferencia(Long usuarioId) {
        Preferencia preferencia = preferenciaRepository.findByUsuarioId(usuarioId);
        if (preferencia == null) {
            preferencia = new Preferencia();
            preferencia.setUsuarioId(usuarioId);
            preferencia.setGeneroPreferido("TODOS");
            preferencia.setIdadeMinima(IDADE_MINIMA);
            preferencia.setIdadeMaxima(99);
            preferencia = preferenciaRepository.save(preferencia);
        }
        return preferencia;
    }

    @Transactional
    public Usuario cadastrar(Usuario dto) {
        if (estaVazio(dto.getNome())) {
            throw requisicaoInvalida("Nome é obrigatório.");
        }
        if (estaVazio(dto.getEmail()) || !dto.getEmail().trim().matches(REGEX_EMAIL)) {
            throw requisicaoInvalida("E-mail obrigatório e válido.");
        }
        String email = dto.getEmail().trim().toLowerCase();
        if (usuarioRepository.existsByEmail(email)) {
            throw new ApiExcecao(HttpStatus.CONFLICT, "E-mail já cadastrado.");
        }
        if (dto.getSenha() == null || dto.getSenha().length() < 6) {
            throw requisicaoInvalida("A senha deve ter no mínimo 6 caracteres.");
        }
        if (dto.getDataNascimento() == null || dto.getDataNascimento().isAfter(LocalDate.now())) {
            throw requisicaoInvalida("Data de nascimento inválida.");
        }

        String genero = validarGenero(dto.getGenero(), false);

        if (estaVazio(dto.getCidade())) {
            throw requisicaoInvalida("Cidade é obrigatória.");
        }
        if (estaVazio(dto.getEstado()) || dto.getEstado().trim().length() != 2) {
            throw requisicaoInvalida("UF deve ter 2 letras.");
        }
        if (estaVazio(dto.getUnidadeSenai())) {
            throw requisicaoInvalida("Unidade do SENAI é obrigatória.");
        }
        if (dto.getUnidadeSenai().trim().length() > 100) {
            throw requisicaoInvalida("Unidade do SENAI deve ter no máximo 100 caracteres.");
        }

        Usuario usuario = new Usuario();
        usuario.setNome(dto.getNome().trim());
        usuario.setEmail(email);
        usuario.setSenha(dto.getSenha());
        usuario.setDataNascimento(dto.getDataNascimento());
        usuario.setGenero(genero);
        usuario.setCidade(dto.getCidade().trim());
        usuario.setEstado(dto.getEstado().trim().toUpperCase());
        usuario.setUnidadeSenai(dto.getUnidadeSenai().trim());

        if (usuario.getIdade() < IDADE_MINIMA) {
            throw requisicaoInvalida("Idade mínima: " + IDADE_MINIMA + " anos.");
        }

        usuario = usuarioRepository.save(usuario);
        buscarOuCriarPreferencia(usuario.getId());
        return usuario;
    }

    public Map<String, Object> entrar(Usuario dto) {
        if (estaVazio(dto.getEmail()) || dto.getSenha() == null) {
            throw requisicaoInvalida("Informe e-mail e senha.");
        }
        Usuario usuario = usuarioRepository.findByEmail(dto.getEmail().trim().toLowerCase());
        if (usuario == null || !usuario.getSenha().equals(dto.getSenha())) {
            throw new ApiExcecao(HttpStatus.UNAUTHORIZED, "E-mail ou senha inválidos.");
        }
        if (!"ACTIVE".equals(usuario.getStatus())) {
            throw new ApiExcecao(HttpStatus.FORBIDDEN, "Conta inativa.");
        }
        String token = autenticacaoService.criarTokenUsuario(usuario.getId());
        Map<String, Object> resultado = new LinkedHashMap<>();
        resultado.put("token", token);
        resultado.put("user", usuario);
        return resultado;
    }

    @Transactional
    public Usuario atualizarPerfil(Long id, Usuario dto) {
        Usuario usuario = buscarUsuario(id);

        if (dto.getNome() != null) {
            if (estaVazio(dto.getNome())) {
                throw requisicaoInvalida("Nome é obrigatório.");
            }
            usuario.setNome(dto.getNome().trim());
        }
        if (dto.getBiografia() != null) {
            if (dto.getBiografia().length() > 500) {
                throw requisicaoInvalida("Bio deve ter no máximo 500 caracteres.");
            }
            usuario.setBiografia(dto.getBiografia().trim());
        }
        if (dto.getCidade() != null) {
            if (estaVazio(dto.getCidade())) {
                throw requisicaoInvalida("Cidade é obrigatória.");
            }
            usuario.setCidade(dto.getCidade().trim());
        }
        if (dto.getEstado() != null) {
            if (dto.getEstado().trim().length() != 2) {
                throw requisicaoInvalida("UF deve ter 2 letras.");
            }
            usuario.setEstado(dto.getEstado().trim().toUpperCase());
        }
        if (dto.getUnidadeSenai() != null) {
            if (estaVazio(dto.getUnidadeSenai())) {
                throw requisicaoInvalida("Unidade do SENAI é obrigatória.");
            }
            if (dto.getUnidadeSenai().trim().length() > 100) {
                throw requisicaoInvalida("Unidade do SENAI deve ter no máximo 100 caracteres.");
            }
            usuario.setUnidadeSenai(dto.getUnidadeSenai().trim());
        }
        if (dto.getEmail() != null) {
            if (estaVazio(dto.getEmail()) || !dto.getEmail().trim().matches(REGEX_EMAIL)) {
                throw requisicaoInvalida("E-mail obrigatório e válido.");
            }
            String novoEmail = dto.getEmail().trim().toLowerCase();
            if (!novoEmail.equals(usuario.getEmail()) && usuarioRepository.existsByEmail(novoEmail)) {
                throw new ApiExcecao(HttpStatus.CONFLICT, "E-mail já cadastrado.");
            }
            usuario.setEmail(novoEmail);
        }

        if (dto.getInteresses() != null && !dto.getInteresses().isEmpty()) {
            List<String> nomes = new ArrayList<>();
            for (Interesse enviado : dto.getInteresses()) {
                String item = enviado.getNome();
                if (item != null && !item.trim().isEmpty()) {
                    String nome = item.trim();
                    if (nome.length() > 50) {
                        throw requisicaoInvalida("Interesse muito longo (máximo 50 caracteres).");
                    }
                    boolean repetido = false;
                    for (String existente : nomes) {
                        if (existente.equalsIgnoreCase(nome)) {
                            repetido = true;
                        }
                    }
                    if (!repetido) {
                        nomes.add(nome);
                    }
                }
            }
            Set<Interesse> novosInteresses = new HashSet<>();
            for (String nome : nomes) {
                Interesse interesse = interesseRepository.findByNome(nome);
                if (interesse == null) {
                    interesse = new Interesse();
                    interesse.setNome(nome);
                    interesse = interesseRepository.save(interesse);
                }
                novosInteresses.add(interesse);
            }
            usuario.getInteresses().clear();
            usuario.getInteresses().addAll(novosInteresses);
        }

        return usuarioRepository.save(usuario);
    }

    public Preferencia buscarPreferencias(Long id) {
        buscarUsuario(id);
        return buscarOuCriarPreferencia(id);
    }

    @Transactional
    public Preferencia atualizarPreferencias(Long id, Preferencia dto) {
        buscarUsuario(id);
        Preferencia preferencia = buscarOuCriarPreferencia(id);

        if (dto.getGeneroPreferido() != null) {
            preferencia.setGeneroPreferido(validarGenero(dto.getGeneroPreferido(), true));
        }
        if (dto.getIdadeMinima() != null) {
            preferencia.setIdadeMinima(dto.getIdadeMinima());
        }
        if (dto.getIdadeMaxima() != null) {
            preferencia.setIdadeMaxima(dto.getIdadeMaxima());
        }

        if (preferencia.getIdadeMinima() == null || preferencia.getIdadeMinima() < IDADE_MINIMA) {
            throw requisicaoInvalida("Idade mínima da faixa etária: " + IDADE_MINIMA + " anos.");
        }
        if (preferencia.getIdadeMaxima() == null || preferencia.getIdadeMaxima() < preferencia.getIdadeMinima()
                || preferencia.getIdadeMaxima() > 120) {
            throw requisicaoInvalida("Faixa etária inválida.");
        }
        return preferenciaRepository.save(preferencia);
    }

    public List<String> listarInteresses() {
        List<String> nomes = new ArrayList<>();
        for (Interesse interesse : interesseRepository.findAll()) {
            nomes.add(interesse.getNome());
        }
        Collections.sort(nomes);
        return nomes;
    }

    public Usuario salvarFoto(Long id, MultipartFile arquivo) {
        Usuario usuario = buscarUsuario(id);

        if (arquivo == null || arquivo.isEmpty()) {
            throw requisicaoInvalida("Envie um arquivo de imagem.");
        }

        String original = arquivo.getOriginalFilename();
        if (original == null) {
            original = "";
        }
        original = original.toLowerCase();
        String extensao = "";
        if (original.contains(".")) {
            extensao = original.substring(original.lastIndexOf('.') + 1);
        }
        String tipo = arquivo.getContentType();
        if (tipo == null) {
            tipo = "";
        }
        List<String> permitidas = Arrays.asList("jpg", "jpeg", "png", "webp", "gif");
        if (!permitidas.contains(extensao) || !tipo.startsWith("image/")) {
            throw requisicaoInvalida("Formato inválido. Use jpg, jpeg, png, webp ou gif.");
        }

        String nomeArquivo = "user-" + id + "-" + UUID.randomUUID() + "." + extensao;
        Path pasta = Paths.get(pastaUploads).toAbsolutePath();
        try {
            Files.createDirectories(pasta);
            arquivo.transferTo(pasta.resolve(nomeArquivo).toFile());
        } catch (IOException e) {
            throw new ApiExcecao(HttpStatus.INTERNAL_SERVER_ERROR, "Erro ao salvar a foto.");
        }

        apagarArquivoFoto(usuario.getFotoUrl());
        usuario.setFotoUrl("/uploads/" + nomeArquivo);
        return usuarioRepository.save(usuario);
    }

    public void removerFoto(Long id) {
        Usuario usuario = buscarUsuario(id);
        apagarArquivoFoto(usuario.getFotoUrl());
        usuario.setFotoUrl(null);
        usuarioRepository.save(usuario);
    }

    private void apagarArquivoFoto(String fotoUrl) {
        if (fotoUrl != null && fotoUrl.startsWith("/uploads/")) {
            try {
                Path pasta = Paths.get(pastaUploads).toAbsolutePath();
                Files.deleteIfExists(pasta.resolve(fotoUrl.substring("/uploads/".length())));
            } catch (IOException e) {
            }
        }
    }

    public void alterarSenha(Long id, Map<String, String> dto) {
        Usuario usuario = buscarUsuario(id);
        String senhaAtual = dto.get("currentPassword");
        String novaSenha = dto.get("newPassword");
        if (senhaAtual == null || !usuario.getSenha().equals(senhaAtual)) {
            throw new ApiExcecao(HttpStatus.UNAUTHORIZED, "Senha atual incorreta.");
        }
        if (novaSenha == null || novaSenha.length() < 6) {
            throw requisicaoInvalida("A nova senha deve ter no mínimo 6 caracteres.");
        }
        usuario.setSenha(novaSenha);
        usuarioRepository.save(usuario);
    }

    @Transactional
    public void excluirConta(Long id) {
        Usuario usuario = buscarUsuario(id);
        curtidaRepository.deleteByUsuarioIdOrAlvoId(id, id);
        combinacaoRepository.deleteByUsuario1IdOrUsuario2Id(id, id);
        preferenciaRepository.deleteByUsuarioId(id);
        apagarArquivoFoto(usuario.getFotoUrl());
        usuarioRepository.delete(usuario);
        autenticacaoService.removerTodosDoUsuario(id);
    }
}
