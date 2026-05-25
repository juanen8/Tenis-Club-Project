package com.zaitec.tenisclub.dominio.ports.in;

import com.zaitec.tenisclub.dominio.model.Tournament;

public interface AutofillTournamentUseCase {

    Tournament autofill(String tournamentId, int targetParticipants);

}