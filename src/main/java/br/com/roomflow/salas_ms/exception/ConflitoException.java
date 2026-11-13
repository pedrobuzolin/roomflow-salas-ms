package br.com.roomflow.salas_ms.exception;

import static br.com.roomflow.salas_ms.exception.TipoErro.CONFLITO;

public class ConflitoException extends ApiException {
    public ConflitoException(String message) {
        super(message, CONFLITO);
    }
}
