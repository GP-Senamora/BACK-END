package com.senamora.controller;

import com.senamora.service.AutenticacaoService;
import com.senamora.service.SocialService;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api")
@Tag(name = "Descobrir pessoas e matches")
public class DescobrirController {

    @Autowired
    private SocialService socialService;

    @Autowired
    private AutenticacaoService autenticacaoService;

    @GetMapping("/discover")
    public ResponseEntity<List<Map<String, Object>>> descobrir(
            @RequestHeader(value = "token", required = false) String token) {
        Long usuarioId = autenticacaoService.exigirUsuario(token);
        return ResponseEntity.ok(socialService.descobrir(usuarioId));
    }

    @PostMapping("/discover/{id}/like")
    public ResponseEntity<Map<String, Object>> curtir(@RequestHeader(value = "token", required = false) String token,
                                                      @PathVariable("id") Long id) {
        Long usuarioId = autenticacaoService.exigirUsuario(token);
        return ResponseEntity.ok(socialService.avaliar(usuarioId, id, "LIKE"));
    }

    @PostMapping("/discover/{id}/pass")
    public ResponseEntity<Map<String, Object>> passar(@RequestHeader(value = "token", required = false) String token,
                                                      @PathVariable("id") Long id) {
        Long usuarioId = autenticacaoService.exigirUsuario(token);
        return ResponseEntity.ok(socialService.avaliar(usuarioId, id, "PASS"));
    }

    @GetMapping("/matches")
    public ResponseEntity<List<Map<String, Object>>> combinacoes(
            @RequestHeader(value = "token", required = false) String token) {
        Long usuarioId = autenticacaoService.exigirUsuario(token);
        return ResponseEntity.ok(socialService.minhasCombinacoes(usuarioId));
    }
}
