package com.zaitec.tenisclub.infrastructure.out.persistence.dto;

import java.time.LocalDate;
import java.time.LocalTime;
import io.swagger.v3.oas.annotations.media.Schema;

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

    @Schema(example = "14:00") //Cambio en los Example Value de Swagger, el resto los realiza bien
    private LocalTime startTime;

    @Schema(example = "15:00")
    private LocalTime endTime;

    private String status;
}
