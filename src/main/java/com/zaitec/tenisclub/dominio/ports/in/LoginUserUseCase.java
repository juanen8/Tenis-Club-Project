package com.zaitec.tenisclub.dominio.ports.in;
import com.zaitec.tenisclub.dominio.model.User;

// Puerto de entrada para la autenticación de usuarios.
public interface LoginUserUseCase {
    // Devuelve el usuario autenticado si email/contraseña son válidos.
    User loginUser(String email, String password);
}
