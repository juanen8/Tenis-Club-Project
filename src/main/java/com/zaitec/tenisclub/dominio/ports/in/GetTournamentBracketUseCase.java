package com.zaitec.tenisclub.dominio.ports.in;

import com.zaitec.tenisclub.dominio.model.TournamentBracket;

public interface GetTournamentBracketUseCase {
    TournamentBracket getTournamentBracket(String tournamentId);
}