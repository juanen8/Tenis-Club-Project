package com.zaitec.tenisclub.dominio.exception;

// Se lanza cuando un usuario intenta realizar una acción para la cual no tiene permisos.
public class UserForbiddenException extends RuntimeException {
    public UserForbiddenException(String message) {
        super(message);
    }
}