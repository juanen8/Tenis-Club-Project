package com.zaitec.tenisclub.dominio.ports.in;

public interface DeleteUserUseCase {
    void deleteUser(String id, String password);
}
