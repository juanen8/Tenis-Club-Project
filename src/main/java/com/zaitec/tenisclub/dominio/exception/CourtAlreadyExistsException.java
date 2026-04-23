package com.zaitec.tenisclub.dominio.exception;

public class CourtAlreadyExistsException extends RuntimeException {

    public CourtAlreadyExistsException(String message) {
        super(message);
    }
}

