package com.zaitec.tenisclub.dominio.exception;

//Se lanzará cuando el usuario no esté autorizado a realizar una acción
public class UnauthorizedException extends RuntimeException {

    public UnauthorizedException(String message) {
        super(message);
    }
}