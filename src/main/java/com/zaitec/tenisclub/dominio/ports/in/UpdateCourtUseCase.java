package com.zaitec.tenisclub.dominio.ports.in;

import com.zaitec.tenisclub.dominio.model.Court;

// Puerto de entrada para operaciones de edición de pistas.
public interface UpdateCourtUseCase {
    // Actualiza una pista por nombre y devuelve la entidad resultante.
    Court updateCourt(String name, Court court);
    // Recupera una pista por nombre o lanza excepción si no existe.
    Court findCourtByName(String name);
}
