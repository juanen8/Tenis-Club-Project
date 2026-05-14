package com.zaitec.tenisclub.dominio.ports.in;

import com.zaitec.tenisclub.dominio.model.Tournament;

public interface CreateTournamentUseCase {
    Tournament createTournament(Tournament tournament);// Agrega un nuevo torneo al sistema
}