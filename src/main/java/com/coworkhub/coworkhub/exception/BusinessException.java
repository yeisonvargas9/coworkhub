package com.coworkhub.coworkhub.exception;

/** Se viola una regla de negocio o hay un duplicado. Responde 409. */
public class BusinessException extends RuntimeException {

    private final String code;

    public BusinessException(String code, String message) {
        super(message);
        this.code = code;
    }

    public String getCode() {
        return code;
    }
}
