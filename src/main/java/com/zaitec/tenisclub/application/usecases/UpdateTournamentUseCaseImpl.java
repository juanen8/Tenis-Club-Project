package com.zaitec.tenisclub.application.usecases;

import com.zaitec.tenisclub.dominio.exception.TournamentBadRequestException;
import com.zaitec.tenisclub.dominio.exception.MatchNotFoundException;
import com.zaitec.tenisclub.dominio.exception.TournamentNotFoundException;
import com.zaitec.tenisclub.dominio.model.Match;
import com.zaitec.tenisclub.dominio.model.Tournament;
import com.zaitec.tenisclub.dominio.model.TournamentStatus;
import com.zaitec.tenisclub.dominio.ports.in.UpdateTournamentUseCase;
import com.zaitec.tenisclub.dominio.ports.out.TournamentRepository;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class UpdateTournamentUseCaseImpl implements UpdateTournamentUseCase {

    private final TournamentRepository tournamentRepository;

    public UpdateTournamentUseCaseImpl(TournamentRepository tournamentRepository) {
        this.tournamentRepository = tournamentRepository;
    }

    @Override
    public Tournament updateTournament(String id, Tournament updated) {
        Tournament tournament = tournamentRepository.findById(id);
        if (tournament == null) {
            throw new TournamentNotFoundException("Torneo con id '" + id + "' no encontrado.");
        }

        // Actualizar campos solo si no son null
        if (updated.getName() != null && !updated.getName().isBlank()) {
            tournament.setName(updated.getName());
        }
        if (updated.getLocation() != null && !updated.getLocation().isBlank()) {
            tournament.setLocation(updated.getLocation());
        }
        if (updated.getStartDate() != null) {
            tournament.setStartDate(updated.getStartDate());
        }
        if (updated.getEndDate() != null) {
            tournament.setEndDate(updated.getEndDate());
        }
        if (updated.getMaxParticipants() != null && updated.getMaxParticipants() > 0) {
            tournament.setMaxParticipants(updated.getMaxParticipants());
        }

        tournamentRepository.update(tournament);
        return tournament;
    }

    public Tournament updateMatch(String tournamentId, String matchId,
                                  Integer scorePlayer1, Integer scorePlayer2) {
        if (scorePlayer1 == null || scorePlayer2 == null) {
            throw new TournamentBadRequestException("Debes indicar los dos marcadores del partido.");
        }

        Tournament tournament = tournamentRepository.findById(tournamentId);
        if (tournament == null) {
            throw new TournamentNotFoundException("Torneo con id '" + tournamentId + "' no encontrado.");
        }

        List<Match> matches = tournament.getMatches();
        if (matches == null) {
            throw new MatchNotFoundException("El torneo no tiene partidos.");
        }

        // Buscar el partido por id
        Match target = matches.stream()
                .filter(m -> matchId.equals(m.getId()))
                .findFirst()
                .orElseThrow(() -> new MatchNotFoundException(
                        "Partido con id '" + matchId + "' no encontrado en el torneo."));

        target.setScorePlayer1(scorePlayer1);
        target.setScorePlayer2(scorePlayer2);

        // AC2: Determinar ganador (mayor marcador; en empate gana player1 por defecto)
        String winner = (scorePlayer1 >= scorePlayer2) ? target.getPlayer1() : target.getPlayer2();
        target.setWinner(winner);

        // AC2: Promocionar ganador al siguiente partido del bracket
        if (target.getNextMatchId() != null) {
            matches.stream()
                    .filter(m -> target.getNextMatchId().equals(m.getId()))
                    .findFirst()
                    .ifPresent(next -> {
                        if (next.getPlayer1() == null) {
                            next.setPlayer1(winner);
                        } else {
                            next.setPlayer2(winner);
                        }
                    });
        }

        // AC3: Si es la final, el torneo pasa a FINISHED
        if (target.isFinal()) {
            tournament.setStatus(TournamentStatus.FINISHED);
        }

        tournamentRepository.update(tournament);
        return tournament;
    }
}