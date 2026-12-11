package com.coworkhub.coworkhub.exception;

/** El recurso pedido no existe. Responde 404. */
public class ResourceNotFoundException extends RuntimeException {

    public ResourceNotFoundException(String message) {
        super(message);
    }
}
