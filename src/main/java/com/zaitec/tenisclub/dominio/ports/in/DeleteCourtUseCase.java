package com.zaitec.tenisclub.dominio.ports.in;

import com.zaitec.tenisclub.dominio.model.Court;

// Puerto de entrada para operaciones de eliminación de pistas.
public interface DeleteCourtUseCase {
     // Elimina una pista por id.
     void deleteCourt(String id);
     // Recupera una pista por id o lanza excepción si no existe.
     Court findCourtById(String id);
}
