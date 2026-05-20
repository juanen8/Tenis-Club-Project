package com.zaitec.tenisclub.application.usecases;

import java.util.List;

import org.springframework.stereotype.Service;

import com.zaitec.tenisclub.dominio.exception.MatchNotFoundException;
import com.zaitec.tenisclub.dominio.exception.TournamentBadRequestException;
import com.zaitec.tenisclub.dominio.exception.TournamentNotFoundException;
import com.zaitec.tenisclub.dominio.model.Match;
import com.zaitec.tenisclub.dominio.model.Tournament;
import com.zaitec.tenisclub.dominio.model.TournamentStatus;
import com.zaitec.tenisclub.dominio.ports.in.UpdateMatchUseCase;
import com.zaitec.tenisclub.dominio.ports.out.TournamentRepository;

@Service
public class UpdateMatchUseCaseImpl implements UpdateMatchUseCase {

    private final TournamentRepository tournamentRepository;

    public UpdateMatchUseCaseImpl(TournamentRepository tournamentRepository) {
        this.tournamentRepository = tournamentRepository;
    }

    @Override
    public Tournament updateMatch(String tournamentId, String matchId,
                                  Integer scorePlayer1, Integer scorePlayer2) {
        // 1) Validaciones de entrada del marcador.
        if (scorePlayer1 == null || scorePlayer2 == null) {
            throw new TournamentBadRequestException("Debes indicar los dos marcadores del partido.");
        }

        if (scorePlayer1 < 0 || scorePlayer2 < 0) {
            throw new TournamentBadRequestException("Los marcadores no pueden ser negativos.");
        }

        Tournament tournament = tournamentRepository.findById(tournamentId);
        if (tournament == null) {
            throw new TournamentNotFoundException("Torneo con id '" + tournamentId + "' no encontrado.");
        }

        if (tournament.getStatus() != TournamentStatus.IN_PROGRESS) {
            throw new TournamentBadRequestException("Solo se puede registrar marcador en torneos en curso.");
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

        if (target.getPlayer1() == null || target.getPlayer2() == null) {
            throw new TournamentBadRequestException("El partido aun no tiene ambos jugadores asignados.");
        }

        if (scorePlayer1.equals(scorePlayer2)) {
            throw new TournamentBadRequestException("En eliminatoria no se permiten empates en el resultado final.");
        }

        // 2) Persistimos resultado del partido actual.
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

        // 3) Se guarda el torneo completo porque los partidos son embebidos.
        tournamentRepository.update(tournament);
        return tournament;
    }
}