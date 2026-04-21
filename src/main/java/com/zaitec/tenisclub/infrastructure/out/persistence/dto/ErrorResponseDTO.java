package com.zaitec.tenisclub.infrastructure.out.persistence.dto;

import lombok.AllArgsConstructor;
import lombok.Data;

@Data
@AllArgsConstructor
public class ErrorResponseDTO {
    private int status;
    private String error;
    private String message;
} //Cambiado la devolución de "Error" por defecto a una personalizada.