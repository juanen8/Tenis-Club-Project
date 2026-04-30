package com.zaitec.tenisclub.dominio.exception;

// Se lanza cuando la reserva entra en conflicto con otra existente.
public class BookingConflictException extends RuntimeException {
    public BookingConflictException(String message) {
        super(message);
    }
}
