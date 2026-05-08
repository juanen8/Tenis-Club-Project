package com.zaitec.tenisclub.dominio.exception;

// Se lanza cuando falla la autenticación de un usuario.
public class LoginUserException extends RuntimeException {
    public LoginUserException(String message) {

        super(message);
    }
}
