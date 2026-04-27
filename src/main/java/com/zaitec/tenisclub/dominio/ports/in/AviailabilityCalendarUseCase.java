package com.zaitec.tenisclub.dominio.ports.in;

import java.time.LocalDate;
import java.util.List;
import java.util.Map;

import com.zaitec.tenisclub.dominio.model.AvailabilityCalendar;


public interface AviailabilityCalendarUseCase {
       Map<String, List<AvailabilityCalendar>> getAvailabilityCalendar(LocalDate date);
       //List ayuda a organizar la disponibilidad por horas, y el Map asocia cada hora con su disponibilidad correspondiente.
       //Map se usa para asociar cada hora del día con su disponibilidad correspondiente, lo que facilita la consulta de la disponibilidad para cada hora específica.
       //getAvailabilityCalendar es un método que recibe una fecha (LocalDate) y devuelve un mapa (Map) donde la clave es una cadena (String) que representa la hora del día, 
       // y el valor es una lista (List) de objetos AvailabilityCalendar que contienen información sobre la disponibilidad para esa hora específica.
       //LocalDate se utiliza para representar la fecha para la cual se desea obtener el calendario de disponibilidad, lo que permite consultar la disponibilidad para un día específico.
}
