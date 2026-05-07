package com.zaitec.tenisclub.dominio.ports.in;


//Cancelar una reserva por id
public interface CancelBookingUseCase {

    void cancelBooking(String bookingId);

}