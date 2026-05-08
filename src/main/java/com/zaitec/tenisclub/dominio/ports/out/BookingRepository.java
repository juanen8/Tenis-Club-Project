package com.zaitec.tenisclub.dominio.ports.out;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.Optional;

import com.zaitec.tenisclub.dominio.model.Booking;


// Puerto de salida para persistencia y consultas de reservas.
public interface BookingRepository {
    // Guarda la reserva y devuelve el resultado persistido.
    Booking guardar(Booking booking);
    // Busca reservas por email de usuario.
    Optional<Booking> buscarPorUserEmail(String userEmail);
    // Busca reservas por nombre de pista.
    Optional<Booking> buscarPorCourtName(String courtName);
    // Busca por fecha y hora de inicio.
    Optional<Booking> buscarPorDateAndTime(LocalDate date, LocalTime startTime);
    // Consulta de solape usada en validaciones de negocio.
    Optional<Booking> buscarPorisCourtOccupied(String courtName, LocalDate date, LocalTime startTime, LocalTime endTime);
    // Devuelve si la pista está ocupada en el rango indicado.
    boolean isCourtOccupied(String courtName, LocalDate date, LocalTime startTime, LocalTime endTime);
}
