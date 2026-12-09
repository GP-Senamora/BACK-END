package com.senamora.controller;

import com.senamora.Entitys.Usuario;
import com.senamora.service.AutenticacaoService;
import com.senamora.service.UsuarioService;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

@RestController
@RequestMapping("/api/auth")
@Tag(name = "Autenticação (cadastro e login)")
public class AutenticacaoController {

    @Autowired
    private UsuarioService usuarioService;

    @Autowired
    private AutenticacaoService autenticacaoService;

    @PostMapping("/register")
    public ResponseEntity<Usuario> cadastrar(@RequestBody Usuario dto) {
        Usuario usuario = usuarioService.cadastrar(dto);
        return ResponseEntity.status(HttpStatus.CREATED).body(usuario);
    }

    @PostMapping("/login")
    public ResponseEntity<Map<String, Object>> entrar(@RequestBody Usuario dto) {
        return ResponseEntity.ok(usuarioService.entrar(dto));
    }

    @PostMapping("/logout")
    public ResponseEntity<Void> sair(@RequestHeader(value = "token", required = false) String token) {
        autenticacaoService.exigirUsuario(token);
        autenticacaoService.remover(token);
        return ResponseEntity.noContent().build();
    }
}
