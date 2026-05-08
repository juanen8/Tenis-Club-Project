package com.zaitec.tenisclub.dominio.ports.in;

import com.zaitec.tenisclub.dominio.model.Court;

// Puerto de entrada para el alta de pistas.
public interface RegisterCourtUseCase {
    // Registra una pista nueva y devuelve la entidad persistida.
    Court registerCourt(Court court);
}
