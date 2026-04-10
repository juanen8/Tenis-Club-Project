package com.zaitec.tenisclub.infrastructure.in.controller.dto;

import lombok.Data;

@Data
public class UserRequestDTO {
    private String userName;
    private String email;
    private String password;
}
