package com.zaitec.tenisclub.dominio.exception;

// Se lanza cuando se solicita un usuario que no existe.
public class UserNotFoundException extends RuntimeException {
    public UserNotFoundException(String message) {
        super(message);
    }
}
