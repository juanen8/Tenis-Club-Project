package com.zaitec.tenisclub.infrastructure.in.controller.handler;

import com.zaitec.tenisclub.dominio.exception.LoginUserException;
import com.zaitec.tenisclub.dominio.exception.UserAlreadyExistsException;
import com.zaitec.tenisclub.dominio.exception.UserBadRequest;
import com.zaitec.tenisclub.infrastructure.out.persistence.dto.ErrorResponseDTO;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

@RestControllerAdvice
public class GlobalExceptionHandler {

    @ExceptionHandler(UserAlreadyExistsException.class)
    public ResponseEntity<ErrorResponseDTO> handleUserAlreadyExists(UserAlreadyExistsException ex) {
        ErrorResponseDTO error = new ErrorResponseDTO(
                HttpStatus.CONFLICT.value(),
                "Conflict",
                ex.getMessage()
        );
        return new ResponseEntity<>(error, HttpStatus.CONFLICT);
        //Como tenemos importado el HTTPStatus, este nos devuelve el conflicto dado el caso. 409.

    }

    @ExceptionHandler(UserBadRequest.class)
    public ResponseEntity<ErrorResponseDTO> handleUserBadRequest(UserBadRequest ex) {
        ErrorResponseDTO error = new ErrorResponseDTO(
                HttpStatus.BAD_REQUEST.value(),
                "Bad Request",
                ex.getMessage()
        );
        return new ResponseEntity<>(error, HttpStatus.BAD_REQUEST);
        //Esta tiene que dar error 400, el cual era validación fallida por nombre, contraseña... En este caso es la contraseña
    }

    @ExceptionHandler(LoginUserException.class)
    public ResponseEntity<ErrorResponseDTO> handleLoginUserException(LoginUserException ex) {
        ErrorResponseDTO error = new ErrorResponseDTO(
                HttpStatus.UNAUTHORIZED.value(),
                "Unauthorize",
                ex.getMessage()
        );
        return new ResponseEntity<>(error, HttpStatus.UNAUTHORIZED);
    }

}