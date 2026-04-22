package com.zaitec.tenisclub.dominio.exception;

public class LoginJwtExeption extends RuntimeException {// Excepción personalizada para manejar errores relacionados con la autenticación JWT, como tokens expirados o inválidos. Esta excepción se lanza desde el servicio de JWT cuando ocurre un error de autenticación, y puede ser manejada por un controlador de excepciones global para devolver una respuesta adecuada al cliente.
    public LoginJwtExeption(String message) {// Constructor que recibe un mensaje de error y lo pasa a la clase base RuntimeException
        super(message);// Llama al constructor de la clase base RuntimeException con el mensaje de error
    }
    
}
