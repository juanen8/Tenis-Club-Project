package com.zaitec.tenisclub.dominio.ports.in;

import com.zaitec.tenisclub.dominio.model.Tournament;

public interface CloseTournamentRegistrationUseCase {
    // Cierra la inscripcion de un torneo si su estado lo permite.
    Tournament closeRegistration(String tournamentId);
}
