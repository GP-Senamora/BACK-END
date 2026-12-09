package com.senamora.controller;

import com.senamora.Entitys.Preferencia;
import com.senamora.Entitys.Usuario;
import com.senamora.service.AutenticacaoService;
import com.senamora.service.UsuarioService;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;

@RestController
@RequestMapping("/api")
@Tag(name = "Perfil, preferências e foto")
public class PerfilController {

    @Autowired
    private UsuarioService usuarioService;

    @Autowired
    private AutenticacaoService autenticacaoService;

    @GetMapping("/profile")
    public ResponseEntity<Usuario> buscarPerfil(@RequestHeader(value = "token", required = false) String token) {
        Long usuarioId = autenticacaoService.exigirUsuario(token);
        return ResponseEntity.ok(usuarioService.buscarUsuario(usuarioId));
    }

    @PutMapping("/profile")
    public ResponseEntity<Usuario> atualizarPerfil(@RequestHeader(value = "token", required = false) String token,
                                                   @RequestBody Usuario dto) {
        Long usuarioId = autenticacaoService.exigirUsuario(token);
        return ResponseEntity.ok(usuarioService.atualizarPerfil(usuarioId, dto));
    }

    @GetMapping("/profile/preferences")
    public ResponseEntity<Preferencia> buscarPreferencias(
            @RequestHeader(value = "token", required = false) String token) {
        Long usuarioId = autenticacaoService.exigirUsuario(token);
        return ResponseEntity.ok(usuarioService.buscarPreferencias(usuarioId));
    }

    @PutMapping("/profile/preferences")
    public ResponseEntity<Preferencia> atualizarPreferencias(
            @RequestHeader(value = "token", required = false) String token,
            @RequestBody Preferencia dto) {
        Long usuarioId = autenticacaoService.exigirUsuario(token);
        return ResponseEntity.ok(usuarioService.atualizarPreferencias(usuarioId, dto));
    }

    @PostMapping(value = "/profile/photo", consumes = "multipart/form-data")
    public ResponseEntity<Usuario> salvarFoto(@RequestHeader(value = "token", required = false) String token,
                                              @RequestParam("file") MultipartFile arquivo) {
        Long usuarioId = autenticacaoService.exigirUsuario(token);
        return ResponseEntity.ok(usuarioService.salvarFoto(usuarioId, arquivo));
    }

    @DeleteMapping("/profile/photo")
    public ResponseEntity<Void> removerFoto(@RequestHeader(value = "token", required = false) String token) {
        Long usuarioId = autenticacaoService.exigirUsuario(token);
        usuarioService.removerFoto(usuarioId);
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/interests")
    public ResponseEntity<List<String>> listarInteresses(
            @RequestHeader(value = "token", required = false) String token) {
        autenticacaoService.exigirUsuario(token);
        return ResponseEntity.ok(usuarioService.listarInteresses());
    }
}
