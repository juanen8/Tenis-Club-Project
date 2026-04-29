package com.zaitec.tenisclub.dominio.model;

import java.time.LocalTime;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class AvailabilityCalendar {
       private LocalTime startTime;// Hora de inicio de la disponibilidad
       private LocalTime endTime;// Hora de fin de la disponibilidad
       private boolean isAvailable;// True si está disponible, false si no lo está

       public String getStatus() {
              return isAvailable ? "Disponible" : "Ocupado";
       }
}
