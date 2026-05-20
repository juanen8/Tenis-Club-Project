package com.zaitec.tenisclub.infrastructure.in.controller.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class UpdateMatchRequestDTO {
    private Integer scorePlayer1;
    private Integer scorePlayer2;
}