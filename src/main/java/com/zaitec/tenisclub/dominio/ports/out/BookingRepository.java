package com.zaitec.tenisclub.dominio.ports.out;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;
import java.util.Optional;
import java.util.List;

import com.zaitec.tenisclub.dominio.model.Booking;


// Puerto de salida para persistencia y consultas de reservas.
public interface BookingRepository {
    // Guarda la reserva y devuelve el resultado persistido.
    Booking guardar(Booking booking);
    // Busca reservas por email de usuario.
    Optional<Booking> buscarPorUserEmail(String userEmail);
    // Obtener TODAS las reservas de un usuario. Es importante hacer 2, el optional devuelve 0:1, mientras que la lista nos devuelve todos los resultados.
    List<Booking> findAllByUserEmailOrderByDateDescail(String userEmail);
    // Busca reservas por nombre de pista.
    Optional<Booking> buscarPorCourtName(String courtName);
    // Busca por fecha y hora de inicio.
    Optional<Booking> buscarPorDateAndTime(LocalDate date, LocalTime startTime);
    // Consulta de solape usada en validaciones de negocio.
    Optional<Booking> buscarPorisCourtOccupied(String courtName, LocalDate date, LocalTime startTime, LocalTime endTime);
    // Devuelve si la pista está ocupada en el rango indicado.
    boolean isCourtOccupied(String courtName, LocalDate date, LocalTime startTime, LocalTime endTime);
    // Localizará la reserva a cancelar
    Optional<Booking> findById(String bookingId);
    // Eliminará la reserva cancelada
    void deleteById(String bookingId);
    // Elimina todas las reservas del usuario indicado.
    void deleteByUserEmail(String userEmail);
}
