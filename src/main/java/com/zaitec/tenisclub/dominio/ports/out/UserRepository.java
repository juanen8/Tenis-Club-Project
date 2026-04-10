package com.zaitec.tenisclub.dominio.ports.out;

import com.zaitec.tenisclub.dominio.model.User;

import java.util.Optional;

public interface UserRepository {
    User guardar(User user);
    Optional<User> buscarPorEmail(String email);
}
