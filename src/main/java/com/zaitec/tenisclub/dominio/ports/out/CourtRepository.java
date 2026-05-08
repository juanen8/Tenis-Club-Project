package com.zaitec.tenisclub.dominio.ports.out;

import java.util.List;
import java.util.Optional;

import com.zaitec.tenisclub.dominio.model.Court;

public interface CourtRepository {
    Court guardar(Court court);
    Optional<Court> buscarPorNombre(String name);
    List<Court> findAll();// Método para obtener todas las pistas disponibles en el club
    void eliminar(String name);// Método para eliminar una pista por su nombre
}
