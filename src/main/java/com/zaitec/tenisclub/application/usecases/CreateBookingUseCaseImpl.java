package com.zaitec.tenisclub.application.usecases;


import org.springframework.stereotype.Service;


import com.zaitec.tenisclub.dominio.model.Booking;
import com.zaitec.tenisclub.dominio.ports.in.CreateBookingUseCase;
import com.zaitec.tenisclub.dominio.ports.out.BookingRepository;


@Service
public class CreateBookingUseCaseImpl implements CreateBookingUseCase {

    private final BookingRepository bookingRepository;


    public CreateBookingUseCaseImpl(BookingRepository bookingRepository) {
        this.bookingRepository = bookingRepository;
    }

    @Override
    public Booking createBooking(Booking booking) {
        // Registramos la reserva en la base de datos
        return bookingRepository.guardar(booking);
    }
}

