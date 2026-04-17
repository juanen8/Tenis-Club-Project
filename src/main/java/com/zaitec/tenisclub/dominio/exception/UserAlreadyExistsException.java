package com.zaitec.tenisclub.dominio.exception;

public class UserAlreadyExistsException extends RuntimeException {

    public UserAlreadyExistsException(String message) {
        super(message); //He añadido la constante de "Ya existe un usuario con el email:" para ahorrar código. Es decir, buscar el mensaje en "RegistrarUserUseCaseImpl" que ya existía
    }
}

