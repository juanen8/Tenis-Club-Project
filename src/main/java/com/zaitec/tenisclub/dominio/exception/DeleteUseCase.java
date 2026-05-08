package com.zaitec.tenisclub.dominio.exception;

// Excepción de dominio para errores en el proceso de eliminación de usuario.
public class DeleteUseCase extends RuntimeException {
    
    public DeleteUseCase(String message) {
        
        super(message);
    }
}
