package com.zaitec.tenisclub.dominio.ports.in;

// Define puerto de entrada y el contrato para eliminar usuario en este caso.
// Define QUÉ hacer, no el CÓMO, ya que de la lógica se encarga el DeleteUserUseCaseImpl.
//En el método deleteUser solicito correo y contraseña para eliminar la cuenta (anonimizar.
public interface DeleteUserUseCase {
    void deleteUser(String email, String password);
}