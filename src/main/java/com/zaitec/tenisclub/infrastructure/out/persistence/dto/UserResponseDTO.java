package com.zaitec.tenisclub.infrastructure.out.persistence.dto;

import lombok.AllArgsConstructor;
import lombok.Data;

@Data
@AllArgsConstructor
public class UserResponseDTO {
    private String id;
    private String userName;
    private String email;
}
