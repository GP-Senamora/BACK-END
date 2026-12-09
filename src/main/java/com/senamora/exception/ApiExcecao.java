package com.senamora.exception;

import org.springframework.http.HttpStatus;

public class ApiExcecao extends RuntimeException {

    private HttpStatus status;

    public ApiExcecao(HttpStatus status, String mensagem) {
        super(mensagem);
        this.status = status;
    }

    public HttpStatus getStatus() {
        return status;
    }
}
