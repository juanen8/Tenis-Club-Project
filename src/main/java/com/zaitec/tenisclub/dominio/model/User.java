package com.zaitec.tenisclub.dominio.model;

import lombok.*;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class User {
    private String id;
    private String userName;
    private String email;
    private String password;
}

//hola