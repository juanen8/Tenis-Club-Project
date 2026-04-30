package com.zaitec.tenisclub.dominio.exception;

// Se lanza ante datos inválidos en la solicitud de reserva.
public class BookingBadRequestException extends RuntimeException {
    public BookingBadRequestException(String message) {
        super(message);
    }
}
