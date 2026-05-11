package com.zaitec.tenisclub.dominio.ports.in;

import com.zaitec.tenisclub.dominio.model.User;
import com.zaitec.tenisclub.infrastructure.in.controller.dto.UpdateUserRequestDTO;

public interface UpdateUserUseCase {
        // Actualiza un usuario por email y devuelve la entidad resultante.
        User updateUser(String email, UpdateUserRequestDTO request);
        // Recupera un usuario por email o lanza excepción si no existe.
        User findUserByEmail(String email);
    
}
