package com.zaitec.tenisclub.dominio.ports.in;
import com.zaitec.tenisclub.dominio.model.User;

public interface LoginUserUseCase {
    User loginUser(String email, String password);
}
