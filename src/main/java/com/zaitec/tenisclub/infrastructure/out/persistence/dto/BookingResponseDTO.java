package com.zaitec.tenisclub.infrastructure.out.persistence.dto;

import java.time.LocalDate;
import java.time.LocalTime;

import lombok.AllArgsConstructor;
import lombok.Data;
//Paso 5.2. DTO de salida
//Esta clase es donde guardamos lo que le mandamos nosotros al cliente
//Separando así nuestro dominio de infrastructure
@Data
@AllArgsConstructor
public class BookingResponseDTO {
    private String id;
    private String courtName;
    private String userEmail;
    private LocalDate date;
    private LocalTime start_time;
    private LocalTime end_time;
    private String status;
}
