package com.zaitec.tenisclub.dominio.ports.in;

// Puerto de entrada para la baja lógica de usuarios.
public interface DeleteUserUseCase {
    // Elimina (anonimiza) un usuario validando id y contraseña.
    void deleteUser(String id, String password);
}
