package com.zaitec.tenisclub.dominio.exception;

// Se lanza cuando se solicita una pista que no existe.
public class CourtNotFoundException extends RuntimeException {
    public CourtNotFoundException(String message) {
        super(message);
    }
}
