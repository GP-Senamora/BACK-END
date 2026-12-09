package com.senamora.exception;

import com.fasterxml.jackson.annotation.JsonProperty;

public class ErroPadrao {

    private Integer status;
    private String mensagem;
    private Long dataHora;

    public ErroPadrao(Integer status, String mensagem) {
        this.status = status;
        this.mensagem = mensagem;
        this.dataHora = System.currentTimeMillis();
    }

    public Integer getStatus() {
        return status;
    }

    @JsonProperty("message")
    public String getMensagem() {
        return mensagem;
    }

    @JsonProperty("timestamp")
    public Long getDataHora() {
        return dataHora;
    }
}
