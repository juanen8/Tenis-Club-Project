package com.zaitec.tenisclub.dominio.exception;

public class DeleteUseCase extends RuntimeException {
    public DeleteUseCase(String message) {
        super(message);
    }
}
