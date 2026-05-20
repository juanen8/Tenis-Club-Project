package com.zaitec.tenisclub.dominio.ports.in;

import com.zaitec.tenisclub.dominio.model.Tournament;

public interface JoinTournamentUseCase {


    Tournament join(String tournamentId, String userEmail);


}
