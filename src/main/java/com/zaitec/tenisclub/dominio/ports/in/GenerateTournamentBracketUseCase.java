package com.zaitec.tenisclub.dominio.ports.in;

import com.zaitec.tenisclub.dominio.model.Tournament;

public interface GenerateTournamentBracketUseCase {
    // Genera emparejamientos para el torneo indicado.
    Tournament generateBracket(String tournamentId);
}
