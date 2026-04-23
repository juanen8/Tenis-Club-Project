package com.zaitec.tenisclub.infrastructure.out.persistence.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
//Paso 5.2. DTO de salida
//Esta clase es donde guardamos lo que le mandamos nosotros al cliente
//Separando así nuestro dominio de infrastructure
@Data
@AllArgsConstructor
public class CourtResponseDTO {
    private String id;
    private String name;
    private String type;
    private int court_number;
}
