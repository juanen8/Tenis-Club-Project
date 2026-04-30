package com.zaitec.tenisclub.dominio.model;

import java.time.LocalDate;
import java.time.LocalTime;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;


// Modelo de dominio que representa una reserva de pista.
@Data
@NoArgsConstructor
@AllArgsConstructor
public class Booking {
    private String id;
    private String courtName;
    private String userEmail;
    private LocalDate date;
    private LocalTime startTime;
    private LocalTime endTime;
    private String status;
}