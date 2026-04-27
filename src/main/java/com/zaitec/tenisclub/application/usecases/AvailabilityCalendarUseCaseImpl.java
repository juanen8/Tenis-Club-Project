package com.zaitec.tenisclub.application.usecases;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.springframework.stereotype.Service;

import com.zaitec.tenisclub.dominio.model.AvailabilityCalendar;
import com.zaitec.tenisclub.dominio.model.Court;
import com.zaitec.tenisclub.dominio.ports.in.AviailabilityCalendarUseCase;
import com.zaitec.tenisclub.dominio.ports.out.BookingRepository;
import com.zaitec.tenisclub.dominio.ports.out.CourtRepository;


@Service
public class AvailabilityCalendarUseCaseImpl implements AviailabilityCalendarUseCase {
   
    private final BookingRepository bookingRepository;
    private final CourtRepository courtRepository;

    public AvailabilityCalendarUseCaseImpl(BookingRepository bookingRepository, CourtRepository courtRepository) {
        this.bookingRepository = bookingRepository;
        this.courtRepository = courtRepository;
    }

    @Override
    public Map<String, List<AvailabilityCalendar>> getAvailabilityCalendar(LocalDate date) {// Método para obtener el calendario de disponibilidad para una fecha específica
        Map<String, List<AvailabilityCalendar>> availabilityMap = new HashMap<>();// Mapa para almacenar la disponibilidad de cada pista, donde la clave es el nombre de la pista y el valor es una lista de objetos AvailabilityCalendar que representan la disponibilidad en diferentes horarios

        // Obtener todas las pistas
        List<Court> courts = courtRepository.findAll();// Método para obtener todas las pistas disponibles en el club

        for (Court court : courts) {// Iteramos por cada pista para verificar su disponibilidad
            List<AvailabilityCalendar> availabilityList = new ArrayList<>();// Lista para almacenar la disponibilidad de la pista en diferentes horarios

            // Suponiendo que el club tiene un horario de 8:00 a 22:00 con intervalos de 1 hora
            LocalTime startTime = LocalTime.of(8, 0);// Hora de inicio del horario del club
            LocalTime endTime = LocalTime.of(22, 0);// Hora de fin del horario del club

            while (startTime.isBefore(endTime)) {// Iteramos por cada hora del día
                LocalTime slotEndTime = startTime.plusHours(1);// Calculamos el final del intervalo de tiempo (1 hora después del inicio)

                boolean isAvailable = !bookingRepository.isCourtOccupied(// Verificamos si la pista está ocupada en ese intervalo de tiempo
                    court.getName(), // Nombre de la pista
                    date, // Fecha para la cual estamos verificando la disponibilidad
                    startTime, // Hora de inicio del intervalo
                    slotEndTime// Hora de fin del intervalo
                );

                availabilityList.add(new AvailabilityCalendar(startTime, slotEndTime, isAvailable));// Agregamos la disponibilidad al calendario de la pista
                startTime = slotEndTime;// Avanzamos al siguiente intervalo de tiempo
            }

            availabilityMap.put(court.getName(), availabilityList);// Asociamos la lista de disponibilidad con el nombre de la pista en el mapa
        }

        return availabilityMap;
    }
}
