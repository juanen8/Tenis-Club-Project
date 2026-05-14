package com.zaitec.tenisclub.dominio.exception;

public class TournamentBadRequestException extends RuntimeException {
    public TournamentBadRequestException(String message) {
        super(message);
    }
}