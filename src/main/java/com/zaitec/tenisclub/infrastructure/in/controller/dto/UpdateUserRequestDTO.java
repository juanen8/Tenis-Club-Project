package com.zaitec.tenisclub.infrastructure.in.controller.dto;

import lombok.Data;

@Data
public class UpdateUserRequestDTO {
    private String name;
    private String surname;
    private String password;
    private String phone;
}
