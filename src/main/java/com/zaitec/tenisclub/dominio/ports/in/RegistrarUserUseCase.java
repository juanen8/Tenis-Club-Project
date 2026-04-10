package com.zaitec.tenisclub.dominio.ports.in;

import com.zaitec.tenisclub.dominio.model.User;

public interface RegistrarUserUseCase {
    User crearUser(User user);
}
