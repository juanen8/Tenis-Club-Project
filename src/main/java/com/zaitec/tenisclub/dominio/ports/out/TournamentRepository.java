package com.zaitec.tenisclub.dominio.ports.out;

import java.util.List;
import java.util.Optional;

import com.zaitec.tenisclub.dominio.model.Tournament;

public interface TournamentRepository {
    // Persiste un torneo nuevo.
    Tournament save(Tournament tournament);
    // Recupera un torneo por identificador.
    Tournament findById(String id);
    // Elimina un torneo por identificador.
    void deleteById(String id);
    // Actualiza el torneo completo (documento embebido en Mongo).
    void update(Tournament tournament);
    // Lista completa, usada por procesos automaticos de ciclo de vida.
    List<Tournament> findAll();
    // Operaciones heredadas del flujo previo por email de participante.
    Optional<Tournament> findByEmailParticipant(String emailParticipant);
    void deleteByEmailParticipant(String emailParticipant);
    boolean existsByEmailParticipant(String emailParticipant);

    // Buscar todos los torneos de socio
    List<Tournament> findByParticipantEmail(String email);

    boolean existsByName(String name);
}
