package com.zaitec.tenisclub.dominio.ports.out;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.Optional;



import com.zaitec.tenisclub.dominio.model.Booking;


public interface BookingRepository {
    Booking guardar(Booking booking);
    Optional<Booking> buscarPorUserEmail(String userEmail);
    Optional<Booking> buscarPorCourtName(String courtName);
    Optional<Booking> buscarPorDateAndTime(LocalDate date, LocalTime startTime);
    Optional<Booking> buscarPorisCourtOccupied(String courtName, LocalDate date, LocalTime startTime, LocalTime endTime);
    boolean isCourtOccupied(String courtName, LocalDate date, LocalTime startTime, LocalTime endTime);
}
