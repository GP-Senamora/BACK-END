package com.senamora.service;

import com.senamora.exception.ApiExcecao;
import com.senamora.Entitys.match;
import com.senamora.Entitys.Curtida;
import com.senamora.Entitys.Interesse;
import com.senamora.Entitys.Preferencia;
import com.senamora.Entitys.Usuario;
import com.senamora.repository.CombinacaoRepository;
import com.senamora.repository.CurtidaRepository;
import com.senamora.repository.PreferenciaRepository;
import com.senamora.repository.UsuarioRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;

@Service
public class SocialService {

    @Autowired
    private UsuarioRepository usuarioRepository;

    @Autowired
    private PreferenciaRepository preferenciaRepository;

    @Autowired
    private CurtidaRepository curtidaRepository;

    @Autowired
    private CombinacaoRepository combinacaoRepository;

    public List<Map<String, Object>> descobrir(Long eu) {
        String generoDesejado = "TODOS";
        int idadeMinima = 18;
        int idadeMaxima = 120;

        Preferencia preferencia = preferenciaRepository.findByUsuarioId(eu);
        if (preferencia != null) {
            if (preferencia.getGeneroPreferido() != null) {
                generoDesejado = preferencia.getGeneroPreferido();
            }
            if (preferencia.getIdadeMinima() != null) {
                idadeMinima = preferencia.getIdadeMinima();
            }
            if (preferencia.getIdadeMaxima() != null) {
                idadeMaxima = preferencia.getIdadeMaxima();
            }
        }

        Set<Long> avaliados = new HashSet<>();
        for (Curtida curtida : curtidaRepository.findByUsuarioId(eu)) {
            avaliados.add(curtida.getAlvoId());
        }

        List<Map<String, Object>> resultado = new ArrayList<>();
        for (Usuario usuario : usuarioRepository.findAll()) {
            if (usuario.getId().equals(eu)) {
                continue;
            }
            if (!"ACTIVE".equals(usuario.getStatus())) {
                continue;
            }
            if (avaliados.contains(usuario.getId())) {
                continue;
            }
            if (!generoDesejado.equals("TODOS") && !generoDesejado.equals(usuario.getGenero())) {
                continue;
            }
            int idade = usuario.getIdade();
            if (idade < idadeMinima || idade > idadeMaxima) {
                continue;
            }
            resultado.add(perfilPublico(usuario));
        }
        return resultado;
    }

    @Transactional
    public Map<String, Object> avaliar(Long eu, Long alvoId, String acao) {
        if (alvoId.equals(eu)) {
            throw new ApiExcecao(HttpStatus.BAD_REQUEST, "Você não pode avaliar o próprio perfil.");
        }
        Usuario alvo = usuarioRepository.findById(alvoId).orElse(null);
        if (alvo == null || !"ACTIVE".equals(alvo.getStatus())) {
            throw new ApiExcecao(HttpStatus.NOT_FOUND, "Usuário não encontrado.");
        }
        if (curtidaRepository.findByUsuarioIdAndAlvoId(eu, alvoId) != null) {
            throw new ApiExcecao(HttpStatus.CONFLICT, "Perfil já avaliado.");
        }

        Curtida curtida = new Curtida();
        curtida.setUsuarioId(eu);
        curtida.setAlvoId(alvoId);
        curtida.setAcao(acao);
        curtidaRepository.save(curtida);

        boolean combinou = false;
        if (acao.equals("LIKE")) {
            Curtida inversa = curtidaRepository.findByUsuarioIdAndAlvoId(alvoId, eu);
            if (inversa != null && inversa.getAcao().equals("LIKE")) {
                Long usuario1 = eu < alvoId ? eu : alvoId;
                Long usuario2 = eu < alvoId ? alvoId : eu;

                if (!combinacaoRepository.existsByUsuario1IdAndUsuario2Id(usuario1, usuario2)) {
                    match novaMatch = new match();
                    novaMatch.setUsuario1Id(usuario1);
                    novaMatch.setUsuario2Id(usuario2);
                    combinacaoRepository.save(novaMatch);
                }
                combinou = true;
            }
        }

        Map<String, Object> resultado = new LinkedHashMap<>();
        resultado.put("action", acao);
        resultado.put("match", combinou);
        resultado.put("matchedUser", combinou ? perfilPublico(alvo) : null);
        return resultado;
    }

    public List<Map<String, Object>> minhasCombinacoes(Long eu) {
        List<Map<String, Object>> resultado = new ArrayList<>();
        for (match match : combinacaoRepository.findByUsuario1IdOrUsuario2IdOrderByCriadoEmDesc(eu, eu)) {
            Long outroId = match.getUsuario1Id().equals(eu) ? match.getUsuario2Id() : match.getUsuario1Id();
            Usuario outro = usuarioRepository.findById(outroId).orElse(null);
            if (outro != null) {
                Map<String, Object> item = new LinkedHashMap<>();
                item.put("matchId", match.getId());
                item.put("matchedAt", match.getCriadoEm());
                item.put("user", perfilPublico(outro));
                resultado.add(item);
            }
        }
        return resultado;
    }

    private Map<String, Object> perfilPublico(Usuario usuario) {
        List<String> interesses = new ArrayList<>();
        for (Interesse interesse : usuario.getInteresses()) {
            interesses.add(interesse.getNome());
        }
        Map<String, Object> perfil = new LinkedHashMap<>();
        perfil.put("id", usuario.getId());
        perfil.put("name", usuario.getNome());
        perfil.put("age", usuario.getIdade());
        perfil.put("city", usuario.getCidade());
        perfil.put("state", usuario.getEstado());
        perfil.put("senaiUnit", usuario.getUnidadeSenai());
        perfil.put("bio", usuario.getBiografia());
        perfil.put("photoUrl", usuario.getFotoUrl());
        perfil.put("interests", interesses);
        return perfil;
    }
}
