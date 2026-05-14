package com.zaitec.tenisclub.dominio.ports.in;

import com.zaitec.tenisclub.dominio.model.Tournament;

public interface UpdateTournamentUseCase {
    Tournament updateTournament(String id, Tournament updated);
}