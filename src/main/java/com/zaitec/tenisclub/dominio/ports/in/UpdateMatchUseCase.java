package com.zaitec.tenisclub.dominio.ports.in;

import com.zaitec.tenisclub.dominio.model.Tournament;

public interface UpdateMatchUseCase {
    Tournament updateMatch(String tournamentId, String matchId, Integer scorePlayer1, Integer scorePlayer2);
}