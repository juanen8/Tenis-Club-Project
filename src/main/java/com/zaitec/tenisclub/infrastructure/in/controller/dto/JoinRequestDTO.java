package com.zaitec.tenisclub.infrastructure.in.controller.dto;


import lombok.*;

@Data
public class JoinRequestDTO {
    //De primeras no es necesario porque obtenemos tanto el userEmail como el tournamentId de la URL,
    //pero lo dejamos por si en un futuro se quiere cambiar el endpoint a un POST con body.

}
