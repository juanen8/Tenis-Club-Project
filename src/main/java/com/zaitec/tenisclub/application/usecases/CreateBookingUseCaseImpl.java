package com.zaitec.tenisclub.application.usecases;


import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;


import com.zaitec.tenisclub.dominio.model.Booking;
import com.zaitec.tenisclub.dominio.ports.in.CreateBookingUseCase;
import com.zaitec.tenisclub.dominio.ports.out.BookingRepository;
import com.zaitec.tenisclub.dominio.ports.out.CourtRepository;
import com.zaitec.tenisclub.dominio.ports.out.UserRepository;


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
        // Registramos la reserva en la base de datos
        return bookingRepository.guardar(booking);
    }
    @Override
    public Booking execute(Booking booking) {

        // 1. Obtener el usuario autenticado desde el token
        String emailLogueado = SecurityContextHolder.getContext().getAuthentication().getName();

        // 2. Validar que el usuario existe en nuestra DB
        if (userRepository.buscarPorEmail(emailLogueado).isEmpty()) {
            throw new RuntimeException("Usuario no encontrado");
        }
        // 3. Validar que la pista existe
        if (courtRepository.buscarPorNombre(booking.getCourtName()).isEmpty()) {
            throw new RuntimeException("La pista seleccionada no existe");
        }

        // 4. Validar disponibilidad (Regla de oro)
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

        // 5. Setear datos por defecto
        booking.setStatus("CONFIRMADA");
        
        return bookingRepository.guardar(booking);
    }
}