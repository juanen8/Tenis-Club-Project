package com.zaitec.tenisclub.dominio.exception;

public class UserBadRequest extends RuntimeException {
    public UserBadRequest(String message) {

        super(message);
        //Mensaje de error para la implementacion de los UserBadRequest. Esto hace llamada a cada RegusterUserUseCaseImpl para dar un mensaje personalizado a cada error.
    }
}
