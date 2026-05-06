package com.zaitec.tenisclub.application.usecases;

import java.util.List;

import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;

import com.zaitec.tenisclub.dominio.model.Booking;
import com.zaitec.tenisclub.dominio.ports.in.GetBookingUseCase;
import com.zaitec.tenisclub.dominio.ports.out.BookingRepository;
import com.zaitec.tenisclub.dominio.exception.UnauthorizedException;

/*  Obtiene las reservas del usuario (autenticado), partiendo el email extraído del contrato de seguridad
    El email no entra como parámetro, para centralizar la seguridad
*/

@Service
public class GetBookingUseCaseImpl implements GetBookingUseCase {

    private final BookingRepository bookingRepository; //Acceso a MongoDB

    public GetBookingUseCaseImpl(BookingRepository bookingRepository) {
        this.bookingRepository = bookingRepository;
    }

    @Override
    public List<Booking> getMyBooking() { //Devuelve la lista de reservas del usuario

        String email = SecurityContextHolder.getContext().getAuthentication().getName();

        if (email == null || email.isBlank() || "anonymousUser".equals(email)) { //Valida que el usuario esté logueado y que el token no sea inválido
            throw new UnauthorizedException("Usuario no autenticado");
        }

        return bookingRepository.findAllByUserEmailOrderByDateDescail(email); //Busca todas las reservas del usuario
    }
}