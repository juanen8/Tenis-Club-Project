package com.zaitec.tenisclub.infrastructure.in.controller.dto;

import lombok.AllArgsConstructor;
import lombok.Data;

@Data
@AllArgsConstructor
public class ErrorResponseDTO {
    private String name;
    private String email;
    private String surname;
    private String password;
    private String phone;
    private String role;
}
