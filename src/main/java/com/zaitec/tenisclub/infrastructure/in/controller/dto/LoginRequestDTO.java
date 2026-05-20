package com.zaitec.tenisclub.infrastructure.in.controller.dto;
import lombok.Data;

//Información recibida del cliente para realizar el login
@Data

public class LoginRequestDTO {
    private String email;
    private String password;
}
