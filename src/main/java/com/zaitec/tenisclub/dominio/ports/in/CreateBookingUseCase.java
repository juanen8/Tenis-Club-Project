package com.zaitec.tenisclub.dominio.ports.in;

import com.zaitec.tenisclub.dominio.model.Booking;

// Puerto de entrada para la creación de reservas.
public interface CreateBookingUseCase {
    // Método semántico para crear una reserva.
    Booking createBooking(Booking booking);
    // Método actualmente usado por el controlador para ejecutar el caso de uso.
    Booking execute(Booking booking); 
}
