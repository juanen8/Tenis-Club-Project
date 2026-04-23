package com.zaitec.tenisclub.dominio.ports.out;

import java.util.Optional;

import com.zaitec.tenisclub.dominio.model.Court;

public interface CourtRepository {
    Court guardar(Court court);
    Optional<Court> buscarPorNombre(String name);
}
