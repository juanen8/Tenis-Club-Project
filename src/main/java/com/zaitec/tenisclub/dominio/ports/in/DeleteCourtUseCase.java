package com.zaitec.tenisclub.dominio.ports.in;

import com.zaitec.tenisclub.dominio.model.Court;

// Puerto de entrada para operaciones de eliminación de pistas.
public interface DeleteCourtUseCase {
     // Elimina una pista por nombre.
     void deleteCourt(String name);
     // Recupera una pista por nombre o lanza excepción si no existe.
     Court findCourtByName(String name);
}
