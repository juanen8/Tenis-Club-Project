package com.zaitec.tenisclub.infrastructure.in.controller.dto;

import java.time.LocalDate;
import java.time.LocalTime;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

//Paso 5.1. DTO de entrada
//Esta clase es donde guardamos lo que nos manda el cliente
//Separando así nuestro dominio de infrastructure
//No tiene el Id el cliente no lo conoce, ni rol

@Data
public class BookingRequestDTO {

    //@Schema(example = "Pista Central") //Opcional, prefiero cómo lo interpreta Swagger
    private String courtName;//Obligatorio

    //@Schema(example = "2026-05-06") //Opcional, prefiero cómo lo interpreta Swagger
    private LocalDate date;//Obligatorio

    @Schema(example = "14:00:00")
    private LocalTime startTime;//Obligatorio

    @Schema(example = "15:00:00")
    private LocalTime endTime;//Obligatorio
}