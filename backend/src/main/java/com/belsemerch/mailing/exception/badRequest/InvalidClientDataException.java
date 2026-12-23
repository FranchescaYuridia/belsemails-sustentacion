package com.belsemerch.mailing.exception.badRequest;

/** Datos invalidos en el modulo de clientes (empresas, contactos, etiquetas). */
public class InvalidClientDataException extends BadRequestException {
    public InvalidClientDataException(String message) {
        super(message);
    }
}
