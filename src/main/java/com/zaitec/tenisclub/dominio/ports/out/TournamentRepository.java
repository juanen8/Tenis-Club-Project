package com.zaitec.tenisclub.dominio.ports.out;

import com.zaitec.tenisclub.dominio.model.Tournament;
import java.util.Optional;

public interface TournamentRepository {
    Tournament save(Tournament tournament);// Guarda un torneo en el repositorio
    Tournament findById(String id);// Busca un torneo por su ID
    void deleteById(String id);// Elimina un torneo por su ID
    void update(Tournament tournament);
    Optional<Tournament> findByEmailParticipant(String emailParticipant);
    void deleteByEmailParticipant(String emailParticipant);
    boolean existsByEmailParticipant(String emailParticipant);
    Tournament join(String tournamentId, String userEmail); // Apuntarse a torneo

}
