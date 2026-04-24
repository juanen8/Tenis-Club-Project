package com.zaitec.tenisclub.dominio.ports.in;

import com.zaitec.tenisclub.dominio.model.Booking;

public interface CreateBookingUseCase {
    Booking createBooking(Booking booking);
    Booking execute(Booking booking); 
}
