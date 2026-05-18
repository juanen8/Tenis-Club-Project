package com.zaitec.tenisclub.infrastructure.in.controller.dto;

import lombok.Data;

@Data
public class UpdateCourtRequestDTO {
    private String name;
    private String type;
    // Se recibe como texto para permitir valor vacio en Swagger (no actualizar).
    private String courtNumber;
}
