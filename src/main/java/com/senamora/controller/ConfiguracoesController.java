package com.senamora.controller;

import com.senamora.service.AutenticacaoService;
import com.senamora.service.UsuarioService;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

@RestController
@RequestMapping("/api/settings")
@Tag(name = "Configurações")
public class ConfiguracoesController {

    @Autowired
    private UsuarioService usuarioService;

    @Autowired
    private AutenticacaoService autenticacaoService;

    @PutMapping("/password")
    public ResponseEntity<Void> alterarSenha(@RequestHeader(value = "token", required = false) String token,
                                             @RequestBody Map<String, String> dto) {
        Long usuarioId = autenticacaoService.exigirUsuario(token);
        usuarioService.alterarSenha(usuarioId, dto);
        return ResponseEntity.noContent().build();
    }

    @DeleteMapping("/account")
    public ResponseEntity<Void> excluirConta(@RequestHeader(value = "token", required = false) String token) {
        Long usuarioId = autenticacaoService.exigirUsuario(token);
        usuarioService.excluirConta(usuarioId);
        return ResponseEntity.noContent().build();
    }
}
