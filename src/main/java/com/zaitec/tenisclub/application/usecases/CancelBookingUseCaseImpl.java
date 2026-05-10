package com.zaitec.tenisclub.application.usecases;

import org.springframework.stereotype.Service;

import com.zaitec.tenisclub.dominio.ports.in.CancelBookingUseCase;
import com.zaitec.tenisclub.dominio.ports.out.BookingRepository;
import org.springframework.security.core.context.SecurityContextHolder;
import com.zaitec.tenisclub.dominio.model.Booking;
import com.zaitec.tenisclub.dominio.exception.BookingBadRequestException;

import java.time.LocalDate;
import java.time.LocalTime;

        /*  Esta clase es la encargada de validar la cancelación, modificando el estado de la reserva.
            Necesita acceder a las reservas, pero no accederá a Mongo directamente, usa en puerto del dominio.
            Funcionamiento: Buscamos la reserva, la validamos (comprobamos que exista, si no, devuelve excepcion),
            la cancelación es sólo lógica, no borraremos nada. Finalmente actualizamos la reserva en Mongo.
         */

@Service
public class CancelBookingUseCaseImpl implements CancelBookingUseCase {

    private final BookingRepository bookingRepository;

    public CancelBookingUseCaseImpl(BookingRepository bookingRepository) {
        this.bookingRepository = bookingRepository;

    }

    /*  Buscamos la reserva mediante el id recibido desde el endpoint, obteniendo el email del usuario desde
        el SecurityContext. Luego comprueba que la reserva pertenezca al usuario, para que un usuario que
        conozca tu id no pueda cancelarte la cita.
        También validamos que la reserva no pertenezca al pasado, ya que solo pueden cancelarse reservas futuras.
        La cancelación es lógica, no la vamos a eliminar, cambiaremos el estado.
        Luego enviamos la actualizacion a MongoDB con el metodo guardar
     */

    @Override
    public void cancelBooking(String bookingId) {

        Booking booking = bookingRepository.findById(bookingId)
                .orElseThrow(() -> new BookingBadRequestException("Reserva no encontrada"));

        String email = SecurityContextHolder.getContext().getAuthentication().getName();

        if (!booking.getUserEmail().equals(email)) {
            throw new BookingBadRequestException("No puedes cancelar reservas de otro usuario");
        }

        /* No permitir cancelar reservas pasadas, que no se podrá hacer con el trabajo de front, pero en comprobaciones
           he podido hacerlo, asi que mejor prevenir que curar
           */

        LocalDate today = LocalDate.now();
        LocalTime now = LocalTime.now();

        boolean isPastBooking =
                booking.getDate().isBefore(today) ||
                        (booking.getDate().isEqual(today) &&
                                booking.getStartTime().isBefore(now));

        if (isPastBooking) {
            throw new BookingBadRequestException("No puedes cancelar reservas pasadas");
        }

        // No permitir cancelar una reserva ya cancelada

        if ("CANCELLED".equalsIgnoreCase(booking.getStatus())) {
            throw new BookingBadRequestException("La reserva ya estaba cancelada");
        }

        booking.setStatus("CANCELLED");
        bookingRepository.guardar(booking);

    }
}