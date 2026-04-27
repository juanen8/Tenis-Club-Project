package com.zaitec.tenisclub.application.usecases;


import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;

import com.zaitec.tenisclub.dominio.model.Booking;
import com.zaitec.tenisclub.dominio.ports.in.CreateBookingUseCase;
import com.zaitec.tenisclub.dominio.ports.out.BookingRepository;
import com.zaitec.tenisclub.dominio.ports.out.CourtRepository;
import com.zaitec.tenisclub.dominio.ports.out.UserRepository;
import com.zaitec.tenisclub.dominio.exception.BookingConflictException;


@Service
public class CreateBookingUseCaseImpl implements CreateBookingUseCase {

    private final BookingRepository bookingRepository;
    private final CourtRepository courtRepository;
    private final UserRepository userRepository;

    public CreateBookingUseCaseImpl(BookingRepository bookingRepository, CourtRepository courtRepository, UserRepository userRepository) {
        this.bookingRepository = bookingRepository;
        this.courtRepository = courtRepository;
        this.userRepository = userRepository;
    }

    @Override
    public Booking createBooking(Booking booking) {
        try {
            return bookingRepository.guardar(booking);// Registramos la reserva en la base de datos

        } catch (DataIntegrityViolationException e) { 
            throw new BookingConflictException("Franja ya reservada"); // se lanza una excepcion si se reserva una franja horaria ya ocupada
        }
    }
    @Override
    public Booking execute(Booking booking) {

        // Validamos que la reserva sea de 1 hora exacta (Regla de oro)
        // 1. Calculamos la diferencia entre fin e inicio
        long minutos = java.time.Duration.between(booking.getStartTime(), booking.getEndTime()).toMinutes();

        // 2. Si no son 60 minutos, lanzamos un error que Swagger mostrará
        if (minutos != 60) {
        throw new RuntimeException("Error: Las reservas deben ser de intervalos exactos de 1 hora.");
     }

        // 3. Obtener el usuario autenticado desde el token
        String emailLogueado = SecurityContextHolder.getContext().getAuthentication().getName();

        // 4. Validar que el usuario existe en nuestra DB
        if (userRepository.buscarPorEmail(emailLogueado).isEmpty()) {
            throw new RuntimeException("Usuario no encontrado");
        }
        // 5. Validar que la pista existe
        if (courtRepository.buscarPorNombre(booking.getCourtName()).isEmpty()) {
            throw new RuntimeException("La pista seleccionada no existe");
        }

        // 6. Validar disponibilidad (Regla de oro)
        // Buscamos si hay reservas para esa pista en ese rango horario
        boolean estaOcupada = bookingRepository.isCourtOccupied(
            booking.getCourtName(), 
            booking.getDate(),
            booking.getStartTime(), 
            booking.getEndTime()
        );

        if (estaOcupada) {
            throw new RuntimeException("La pista ya está reservada en ese horario");
        }

        // 7. Setear datos por defecto
        booking.setStatus("CONFIRMADA");
        
        return bookingRepository.guardar(booking);
    }
}