package com.coworkhub.coworkhub.exception;

/** Los datos enviados no son validos. Responde 400. */
public class BadRequestException extends RuntimeException {

    public BadRequestException(String message) {
        super(message);
    }
}
