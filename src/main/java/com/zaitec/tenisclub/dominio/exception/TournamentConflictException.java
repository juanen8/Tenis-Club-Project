package com.zaitec.tenisclub.dominio.exception;

// Excepcion para operaciones validas en sintaxis pero invalidas por estado del torneo.
public class TournamentConflictException extends RuntimeException {
    public TournamentConflictException(String message) {
        super(message);
    }
}
