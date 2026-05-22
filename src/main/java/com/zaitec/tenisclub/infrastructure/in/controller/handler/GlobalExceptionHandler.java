package com.zaitec.tenisclub.infrastructure.in.controller.handler;

import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.dao.DuplicateKeyException;
import java.util.stream.Collectors;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.server.ResponseStatusException;

import com.zaitec.tenisclub.dominio.exception.BookingBadRequestException;
import com.zaitec.tenisclub.dominio.exception.BookingConflictException;
import com.zaitec.tenisclub.dominio.exception.CourtAlreadyExistsException;
import com.zaitec.tenisclub.dominio.exception.CourtNotFoundException;
import com.zaitec.tenisclub.dominio.exception.DeleteUseCase;
import com.zaitec.tenisclub.dominio.exception.LoginJwtExeption;
import com.zaitec.tenisclub.dominio.exception.LoginUserException;
import com.zaitec.tenisclub.dominio.exception.MatchNotFoundException;
import com.zaitec.tenisclub.dominio.exception.TournamentAlreadyExistsException;
import com.zaitec.tenisclub.dominio.exception.TournamentBadRequestException;
import com.zaitec.tenisclub.dominio.exception.TournamentConflictException;
import com.zaitec.tenisclub.dominio.exception.TournamentJoinException;
import com.zaitec.tenisclub.dominio.exception.TournamentLeaveException;
import com.zaitec.tenisclub.dominio.exception.TournamentNotFoundException;
import com.zaitec.tenisclub.dominio.exception.UserAlreadyExistsException;
import com.zaitec.tenisclub.dominio.exception.UserBadRequest;
import com.zaitec.tenisclub.dominio.exception.UserForbiddenException;
import com.zaitec.tenisclub.dominio.exception.UserNotFoundException;
import com.zaitec.tenisclub.infrastructure.out.persistence.dto.ErrorResponseDTO;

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

    @ExceptionHandler(DeleteUseCase.class)
    public ResponseEntity<ErrorResponseDTO> handleDeleteUseCase(DeleteUseCase ex) {
        ErrorResponseDTO error = new ErrorResponseDTO(
                HttpStatus.NOT_FOUND.value(),
                "Not Found",
                ex.getMessage()
        );
        return new ResponseEntity<>(error, HttpStatus.NOT_FOUND);
    }


    @ExceptionHandler(LoginUserException.class)
    public ResponseEntity<ErrorResponseDTO> handleLoginUserException(LoginUserException ex) {
        ErrorResponseDTO error = new ErrorResponseDTO(
                HttpStatus.UNAUTHORIZED.value(),
                "Unauthorized",
                ex.getMessage()
        );
        return new ResponseEntity<>(error, HttpStatus.UNAUTHORIZED);
    }
    
    @ExceptionHandler(LoginJwtExeption.class)// Aquí manejamos la excepción personalizada que lanzamos desde el servicio de JWT cuando el token ha expirado o es inválido. Esta excepción se captura aquí y se devuelve una respuesta con el estado HTTP 401 Unauthorized y un mensaje de error adecuado.
    public ResponseEntity<ErrorResponseDTO> handleLoginJwtExeption(LoginJwtExeption ex) {// Aquí manejamos la excepción personalizada que lanzamos desde el servicio de JWT cuando el token ha expirado o es inválido. Esta excepción se captura aquí y se devuelve una respuesta con el estado HTTP 401 Unauthorized y un mensaje de error adecuado.
        ErrorResponseDTO error = new ErrorResponseDTO(// Creamos un objeto de error con el mensaje de la excepción y el estado HTTP 401 Unauthorized
                HttpStatus.UNAUTHORIZED.value(),// El código de estado HTTP 401 Unauthorized indica que la solicitud no ha sido aplicada porque carece de credenciales de autenticación válidas para el recurso de destino.
                "Unauthorized",// El mensaje de error que se va a devolver al cliente
                ex.getMessage()// El mensaje de error que se va a devolver al cliente, que es el mensaje que se pasó al lanzar la excepción desde el servicio de JWT
        );
        return new ResponseEntity<>(error, HttpStatus.UNAUTHORIZED);// Devolvemos la respuesta con el objeto de error y el estado HTTP 401 Unauthorized
    }

    @ExceptionHandler(CourtAlreadyExistsException.class)
    public ResponseEntity<ErrorResponseDTO> handleCourtAlreadyExists(CourtAlreadyExistsException ex) {
        ErrorResponseDTO error = new ErrorResponseDTO(
                HttpStatus.CONFLICT.value(),
                "Conflict",
                ex.getMessage()
        );
        return new ResponseEntity<>(error, HttpStatus.CONFLICT);
    }

    @ExceptionHandler(BookingBadRequestException.class)
    public ResponseEntity<ErrorResponseDTO> handleBookingBadRequest(BookingBadRequestException ex) {
        ErrorResponseDTO error = new ErrorResponseDTO(
                HttpStatus.BAD_REQUEST.value(),
                "Bad Request",
                ex.getMessage()
        );
        return new ResponseEntity<>(error, HttpStatus.BAD_REQUEST);
    }

    @ExceptionHandler(BookingConflictException.class)
    public ResponseEntity<ErrorResponseDTO> handleConflict(BookingConflictException ex) {
        ErrorResponseDTO error = new ErrorResponseDTO(
                HttpStatus.CONFLICT.value(),
                "Conflict",
                ex.getMessage()
        );
        return new ResponseEntity<>(error, HttpStatus.CONFLICT);
    }

    @ExceptionHandler(CourtNotFoundException.class)
    public ResponseEntity<ErrorResponseDTO> handleCourtNotFoundException(CourtNotFoundException ex) {
        ErrorResponseDTO error = new ErrorResponseDTO(
                HttpStatus.NOT_FOUND.value(),
                "Not Found",
                ex.getMessage()
        );
        return new ResponseEntity<>(error, HttpStatus.NOT_FOUND);
    }

    @ExceptionHandler(UserNotFoundException.class)
    public ResponseEntity<ErrorResponseDTO> handleUserNotFoundException(UserNotFoundException ex) {
        ErrorResponseDTO error = new ErrorResponseDTO(
                HttpStatus.NOT_FOUND.value(),
                "Not Found",
                ex.getMessage()
        );
        return new ResponseEntity<>(error, HttpStatus.NOT_FOUND);
    }

    @ExceptionHandler(UserForbiddenException.class)
    public ResponseEntity<ErrorResponseDTO> handleUserForbidden(UserForbiddenException ex) {
        ErrorResponseDTO error = new ErrorResponseDTO(
                HttpStatus.FORBIDDEN.value(),
                "Forbidden",
                ex.getMessage()
        );
        return new ResponseEntity<>(error, HttpStatus.FORBIDDEN);
    }

    @ExceptionHandler({DuplicateKeyException.class, DataIntegrityViolationException.class})
    public ResponseEntity<ErrorResponseDTO> handleDataIntegrity(RuntimeException ex) {
        ErrorResponseDTO error = new ErrorResponseDTO(
                HttpStatus.CONFLICT.value(),
                "Conflict",
                "Tipo de pista inválido."
        );
        return new ResponseEntity<>(error, HttpStatus.CONFLICT);
    }

    @ExceptionHandler(IllegalArgumentException.class)
    public ResponseEntity<ErrorResponseDTO> handleIllegalArgument(IllegalArgumentException ex) {
        ErrorResponseDTO error = new ErrorResponseDTO(
                HttpStatus.BAD_REQUEST.value(),
                "Bad Request",
                ex.getMessage()
        );
        return new ResponseEntity<>(error, HttpStatus.BAD_REQUEST);
    }

    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<ErrorResponseDTO> handleMethodArgumentNotValid(MethodArgumentNotValidException ex) {
        String details = ex.getBindingResult().getFieldErrors().stream()
                .map(FieldError::getDefaultMessage)
                .collect(Collectors.joining("; "));
        ErrorResponseDTO error = new ErrorResponseDTO(
                HttpStatus.BAD_REQUEST.value(),
                "Bad Request",
                details.isBlank() ? "Datos inválidos en el cuerpo de la solicitud" : details
        );
        return new ResponseEntity<>(error, HttpStatus.BAD_REQUEST);
    }

    @ExceptionHandler(HttpMessageNotReadableException.class)
    public ResponseEntity<ErrorResponseDTO> handleHttpMessageNotReadable(HttpMessageNotReadableException ex) {
        ErrorResponseDTO error = new ErrorResponseDTO(
                HttpStatus.BAD_REQUEST.value(),
                "Bad Request",
                "Cuerpo JSON inválido o tipos de datos incorrectos"
        );
        return new ResponseEntity<>(error, HttpStatus.BAD_REQUEST);
    }

    @ExceptionHandler(ResponseStatusException.class)
public ResponseEntity<ErrorResponseDTO> handleResponseStatusException(ResponseStatusException ex) {

    ErrorResponseDTO error = new ErrorResponseDTO(
            ex.getStatusCode().value(),
            ex.getStatusCode().toString(),
            ex.getReason()
    );

    return new ResponseEntity<>(error, ex.getStatusCode());
}

    @ExceptionHandler(Exception.class)
    public ResponseEntity<ErrorResponseDTO> handleGenericException(Exception ex) {
        ErrorResponseDTO error = new ErrorResponseDTO(
                HttpStatus.INTERNAL_SERVER_ERROR.value(),
                "Internal Server Error",
                "Error interno procesando la solicitud"
        );
        return new ResponseEntity<>(error, HttpStatus.INTERNAL_SERVER_ERROR);
    }

    @ExceptionHandler(TournamentNotFoundException.class)
    public ResponseEntity<ErrorResponseDTO> handleTournamentNotFound(TournamentNotFoundException ex) {
        ErrorResponseDTO error = new ErrorResponseDTO(
                HttpStatus.NOT_FOUND.value(),
                "Not Found",
                ex.getMessage()
        );
        return new ResponseEntity<>(error, HttpStatus.NOT_FOUND);
    }

    @ExceptionHandler(TournamentBadRequestException.class)
    public ResponseEntity<ErrorResponseDTO> handleTournamentBadRequest(TournamentBadRequestException ex) {
        ErrorResponseDTO error = new ErrorResponseDTO(
                HttpStatus.BAD_REQUEST.value(),
                "Bad Request",
                ex.getMessage()
        );
        return new ResponseEntity<>(error, HttpStatus.BAD_REQUEST);
    }

    @ExceptionHandler(TournamentConflictException.class)
    public ResponseEntity<ErrorResponseDTO> handleTournamentConflict(TournamentConflictException ex) {
        ErrorResponseDTO error = new ErrorResponseDTO(
                HttpStatus.CONFLICT.value(),
                "Conflict",
                ex.getMessage()
        );
        return new ResponseEntity<>(error, HttpStatus.CONFLICT);
    }

    @ExceptionHandler(MatchNotFoundException.class)
    public ResponseEntity<ErrorResponseDTO> handleMatchNotFound(MatchNotFoundException ex) {
        ErrorResponseDTO error = new ErrorResponseDTO(
                HttpStatus.NOT_FOUND.value(),
                "Not Found",
                ex.getMessage()
        );
        return new ResponseEntity<>(error, HttpStatus.NOT_FOUND);
    }

    @ExceptionHandler(TournamentJoinException.class)
    public ResponseEntity<ErrorResponseDTO> handleTournamentJoin(TournamentJoinException ex) {
        ErrorResponseDTO error = new ErrorResponseDTO(
                HttpStatus.CONFLICT.value(),
                "Conflict",
                ex.getMessage()
        );
        return new ResponseEntity<>(error, HttpStatus.CONFLICT);
    }

    @ExceptionHandler(TournamentLeaveException.class)
    public ResponseEntity<ErrorResponseDTO> handleTournamentLeave(TournamentLeaveException ex){
        ErrorResponseDTO error = new ErrorResponseDTO(
                HttpStatus.BAD_REQUEST.value(),
                "Bad Request",
                ex.getMessage()
        );
        return new ResponseEntity<>(error, HttpStatus.CONFLICT);
    }

    @ExceptionHandler(TournamentAlreadyExistsException.class)
    public ResponseEntity<ErrorResponseDTO> handleTournamentAlreadyExists(TournamentAlreadyExistsException ex) {
        ErrorResponseDTO error = new ErrorResponseDTO(
                HttpStatus.CONFLICT.value(),
                "Conflict",
                ex.getMessage()
        );
        return new ResponseEntity<>(error, HttpStatus.CONFLICT);
    }
}