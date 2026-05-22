package com.zaitec.tenisclub.dominio.ports.in;

import com.zaitec.tenisclub.dominio.model.TournamentStanding;

import java.util.List;

public interface GetTournamentStandingsUseCase {
    List<TournamentStanding> getStandings(String tournamentId);
}