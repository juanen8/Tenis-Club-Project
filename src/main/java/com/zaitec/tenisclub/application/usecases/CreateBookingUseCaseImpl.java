package com.zaitec.tenisclub.application.usecases;

import java.time.Duration;
import java.time.LocalDateTime;
import java.time.LocalTime;

import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;

import com.zaitec.tenisclub.dominio.exception.BookingBadRequestException;
import com.zaitec.tenisclub.dominio.exception.BookingConflictException;
import com.zaitec.tenisclub.dominio.model.AvailabilityCalendar;
import com.zaitec.tenisclub.dominio.model.Booking;
import com.zaitec.tenisclub.dominio.model.Schedule;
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
        /* El método createBooking es el encargado de manejar la lógica de negocio
         para crear una nueva reserva. Recibe un objeto Booking del dominio,
         realiza varias validaciones para asegurarse de que los datos son correctos
         y que la reserva no se solapa con otras reservas existentes, y finalmente
         guarda la reserva en la base de datos utilizando el repositorio de reservas.
         Si alguna de las validaciones falla, se lanzan excepciones personalizadas
         para indicar el error específico.*/

        return execute(booking);

        /* El método execute es el que contiene toda la lógica de negocio para crear
         una reserva, y se llama desde el método createBooking. Esto permite separar
         la lógica de negocio del método de la interfaz, y también facilita la
         reutilización de la lógica en otros casos de uso si es necesario.*/
    }

    @Override
    public Booking execute(Booking booking) {

        // Valida los campos obligatorios
        if (booking.getCourtName() == null || booking.getCourtName().isBlank()
                || booking.getDate() == null
                || booking.getStartTime() == null
                || booking.getEndTime() == null) {
            throw new BookingBadRequestException("Faltan datos obligatorios para crear la reserva");
        }

        // Valida que las franjas que hemos usado sean franjas en punto
        if (booking.getStartTime().getMinute() != 0 || booking.getEndTime().getMinute() != 0) {
            throw new BookingBadRequestException("Solo se permiten franjas en punto (ejemplo: 12:00-13:00)");
        }

        // Valida que la duración sea exacta
        long minutos = Duration.between(booking.getStartTime(), booking.getEndTime()).toMinutes();

        if (minutos != 60) {
            throw new BookingBadRequestException("Las reservas deben ser de intervalos exactos de 1 hora");
        }

        AvailabilityCalendar schedule;

        // Comprueba así si el día es festivo, antes de qué dia de la semana es. Si es festivo nos da igual si es lunes o sábado
        if (Schedule.HOLIDAYS.contains(booking.getDate())) {

            schedule = Schedule.HOLIDAY_SCHEDULE;

        } else {

            schedule = Schedule.WEEK_SCHEDULE.get(
                    booking.getDate().getDayOfWeek()
            );
        }

        // Si está cerrado devolver la lista vacía
        if (!schedule.isAvailable()) {
            throw new BookingBadRequestException("El club está cerrado ese día");
        }

        LocalTime openingTime = schedule.getStartTime();
        LocalTime closingTime = schedule.getEndTime();

        LocalTime start = booking.getStartTime();
        LocalTime end = booking.getEndTime();

        // Validar que la hora de fin sea posterior a la de inicio
        if (!end.isAfter(start)) {
            throw new BookingBadRequestException("La hora de fin debe ser posterior a la de inicio");
        }

        // Detectar si el horario pasa de media noche
        boolean overnightSchedule = closingTime.isBefore(openingTime);

        if (!overnightSchedule) {
            // Horario normal
            if (start.isBefore(openingTime) || end.isAfter(closingTime)) {
                throw new BookingBadRequestException("Reserva fuera del horario permitido");
            }
        } else {
            // Horario fuera de tiempo
            boolean startValid = !start.isBefore(openingTime) || !start.isAfter(closingTime);
            boolean endValid = !end.isBefore(openingTime) || !end.isAfter(closingTime);

            if (!(startValid && endValid)) {
                throw new BookingBadRequestException("Reserva fuera del horario permitido");
            }
        }

        //Validar que la fecha es pasada
        LocalDateTime fechaHoraReserva = LocalDateTime.of(
                booking.getDate(),
                booking.getStartTime()
        );
// No se pueden crear reservas en horas pasadas o en la hora actual, solo a partir de la siguiente hora en punto
        if (!fechaHoraReserva.isAfter(LocalDateTime.now())) {
            throw new BookingBadRequestException("No se pueden crear reservas en horas pasadas o en la hora actual");
        }

        // Obtener usuario logueado
        String emailLogueado = SecurityContextHolder.getContext().getAuthentication().getName();
        if (emailLogueado == null || emailLogueado.isBlank() || "anonymousUser".equals(emailLogueado)) {
            throw new BookingBadRequestException("No se pudo identificar al usuario autenticado");
        }

        booking.setUserEmail(emailLogueado);
        booking.setStatus("confirmed");

        // Validar si existe el usuario
        if (userRepository.buscarPorEmail(emailLogueado).isEmpty()) {
            throw new BookingBadRequestException("El usuario autenticado no existe en la base de datos activa");
        }

        // Validar si la pista existe
        if (courtRepository.buscarPorNombre(booking.getCourtName()).isEmpty()) {
            throw new BookingBadRequestException("La pista seleccionada no existe");
        }

        // Validar solapamiento
        boolean estaOcupada = bookingRepository.isCourtOccupied(
                booking.getCourtName(),
                booking.getDate(),
                booking.getStartTime(),
                booking.getEndTime()
        );

        if (estaOcupada) {
            throw new BookingConflictException("La pista ya está reservada en ese horario");
        }

        // Guarda la reserva
        return bookingRepository.guardar(booking);
    }
}