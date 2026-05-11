package com.zaitec.tenisclub.dominio.ports.in;

import java.util.List;
import com.zaitec.tenisclub.dominio.model.Booking;

public interface GetBookingUseCase {
    List<Booking> getMyBooking();
}