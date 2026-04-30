package com.zaitec.tenisclub.dominio.ports.in;

import com.zaitec.tenisclub.dominio.model.Court;

// Puerto de entrada para operaciones de edición de pistas.
public interface UpdateCourtUseCase {
    // Actualiza una pista por id y devuelve la entidad resultante.
    Court updateCourt(String id, Court court);
    // Recupera una pista por id o lanza excepción si no existe.
    Court findCourtById(String id);
}
