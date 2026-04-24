package com.zaitec.tenisclub.infrastructure.in.controller.dto;

import java.time.LocalDate;
import java.time.LocalTime;

import lombok.Data;
//Paso 5.1. DTO de entrada
//Esta clase es donde guardamos lo que nos manda el cliente
//Separando así nuestro dominio de infrastructure
//No tiene el Id el cliente no lo conoce, ni rol
@Data
public class BookingRequestDTO {
    private String courtName;//Obligatorio
    private String userEmail;//Obligatorio
    private LocalDate date;//Obligatorio
    private LocalTime startTime;//Obligatorio
    private LocalTime endTime;//Obligatorio
    private String status;//Obligatorio
}