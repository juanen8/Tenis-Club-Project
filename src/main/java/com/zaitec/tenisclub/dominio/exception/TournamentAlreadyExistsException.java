package com.zaitec.tenisclub.dominio.exception;

public class TournamentAlreadyExistsException extends RuntimeException {

    public TournamentAlreadyExistsException(String message) {
        super(message);
    }
}