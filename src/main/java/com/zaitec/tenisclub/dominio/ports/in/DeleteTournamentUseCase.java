package com.zaitec.tenisclub.dominio.ports.in;

import com.zaitec.tenisclub.dominio.model.Tournament;

public interface DeleteTournamentUseCase {
    void deleteTournament(String id);
    Tournament findTournamentById(String id);
}
