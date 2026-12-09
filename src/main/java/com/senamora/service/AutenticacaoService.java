package com.senamora.service;

import com.senamora.exception.ApiExcecao;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;

import java.util.HashMap;
import java.util.Iterator;
import java.util.Map;
import java.util.UUID;

@Service
public class AutenticacaoService {

    private Map<String, Long> tokensUsuarios = new HashMap<>();

    private String limpar(String cabecalho) {
        if (cabecalho == null) {
            return null;
        }
        String token = cabecalho.trim();
        if (token.startsWith("Bearer ")) {
            token = token.substring(7).trim();
        }
        return token;
    }

    public synchronized String criarTokenUsuario(Long usuarioId) {
        String token = UUID.randomUUID().toString();
        tokensUsuarios.put(token, usuarioId);
        return token;
    }

    public synchronized Long exigirUsuario(String cabecalho) {
        String token = limpar(cabecalho);
        Long usuarioId = null;
        if (token != null) {
            usuarioId = tokensUsuarios.get(token);
        }
        if (usuarioId == null) {
            throw new ApiExcecao(HttpStatus.UNAUTHORIZED, "Não autenticado ou sessão expirada.");
        }
        return usuarioId;
    }

    public synchronized void remover(String cabecalho) {
        String token = limpar(cabecalho);
        tokensUsuarios.remove(token);
    }

    public synchronized void removerTodosDoUsuario(Long usuarioId) {
        Iterator<Map.Entry<String, Long>> it = tokensUsuarios.entrySet().iterator();
        while (it.hasNext()) {
            Map.Entry<String, Long> entrada = it.next();
            if (entrada.getValue().equals(usuarioId)) {
                it.remove();
            }
        }
    }
}
