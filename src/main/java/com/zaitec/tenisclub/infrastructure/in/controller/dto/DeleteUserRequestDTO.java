package com.zaitec.tenisclub.infrastructure.in.controller.dto;

import lombok.Data;

@Data
public class DeleteUserRequestDTO {
    private String password; // Pedimos la contraseña para confirmar que el usuario es el dueño de la cuenta
                             // y no un atacante que ha robado el token de autenticación.
} // Si el usuario no proporciona la contraseña correcta, no se eliminará la
  // cuenta. Esto añade una capa adicional de seguridad para proteger las cuentas
  // de los usuarios.
