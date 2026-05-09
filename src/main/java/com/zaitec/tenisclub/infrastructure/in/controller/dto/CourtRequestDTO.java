package com.zaitec.tenisclub.infrastructure.in.controller.dto;

import lombok.Data;

//Paso 5.1. DTO de entrada
//Esta clase es donde guardamos lo que nos manda el cliente
//Separando así nuestro dominio de infrastructure
//No tiene el Id el cliente no lo conoce, ni rol
@Data
public class CourtRequestDTO {
    private String name;// Obligatorio
    private String type;// Obligatorio
    private int courtNumber;// Obligatorio
}