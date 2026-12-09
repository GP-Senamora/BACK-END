package com.senamora.exception;

import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.multipart.MaxUploadSizeExceededException;

@ControllerAdvice
public class ManipuladorDeExcecoes {

    @ExceptionHandler(ApiExcecao.class)
    public ResponseEntity<ErroPadrao> erroApi(ApiExcecao e) {
        ErroPadrao erro = new ErroPadrao(e.getStatus().value(), e.getMessage());
        return ResponseEntity.status(e.getStatus()).body(erro);
    }

    @ExceptionHandler(HttpMessageNotReadableException.class)
    public ResponseEntity<ErroPadrao> corpoInvalido(HttpMessageNotReadableException e) {
        ErroPadrao erro = new ErroPadrao(400, "Corpo da requisição inválido (datas no formato yyyy-MM-dd).");
        return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(erro);
    }

    @ExceptionHandler(MaxUploadSizeExceededException.class)
    public ResponseEntity<ErroPadrao> arquivoGrande(MaxUploadSizeExceededException e) {
        ErroPadrao erro = new ErroPadrao(400, "Arquivo muito grande (máximo 5MB).");
        return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(erro);
    }

    @ExceptionHandler(DataIntegrityViolationException.class)
    public ResponseEntity<ErroPadrao> duplicado(DataIntegrityViolationException e) {
        ErroPadrao erro = new ErroPadrao(409, "Registro duplicado ou inválido.");
        return ResponseEntity.status(HttpStatus.CONFLICT).body(erro);
    }
}
