package com.zaitec.tenisclub.dominio.ports.in;

import com.zaitec.tenisclub.dominio.model.Tournament;

public interface StartTournamentUseCase {
    // Inicia el torneo cuando cumple condiciones de estado y participantes.
    Tournament startTournament(String tournamentId);
}
