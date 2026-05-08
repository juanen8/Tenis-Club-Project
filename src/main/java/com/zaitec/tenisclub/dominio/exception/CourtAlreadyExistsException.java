package com.zaitec.tenisclub.dominio.exception;

// Se lanza cuando se intenta registrar una pista con un nombre ya existente.
public class CourtAlreadyExistsException extends RuntimeException {

    public CourtAlreadyExistsException(String message) {
        super(message);
    }
}

