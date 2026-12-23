package com.belsemerch.mailing.exception.conflict;

/**
 * La peticion es valida, pero choca con el estado actual de los datos
 * (por ejemplo: un RUC duplicado o borrar algo que todavia se esta usando).
 * Se responde con HTTP 409.
 */
public class ConflictException extends RuntimeException {
    public ConflictException(String message) {
        super(message);
    }
}
