package com.zaitec.tenisclub.dominio.ports.out;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.Optional;


import com.zaitec.tenisclub.dominio.model.User;
import com.zaitec.tenisclub.dominio.model.Booking;
import com.zaitec.tenisclub.dominio.model.Court;

public interface BookingRepository {
    Booking guardar(Booking booking);
    Optional<User> buscarPorUserId(String userId);
    Optional<Court> buscarPorCourtId(String courtId);
    Optional<Booking> buscarPorDateAndTime(LocalDate date, LocalTime time);
    
}
