package com.zaitec.tenisclub.application.usecases;

import org.springframework.stereotype.Service;

import com.zaitec.tenisclub.dominio.exception.TournamentBadRequestException;
import com.zaitec.tenisclub.dominio.exception.TournamentConflictException;
import com.zaitec.tenisclub.dominio.exception.TournamentNotFoundException;
import com.zaitec.tenisclub.dominio.model.Tournament;
import com.zaitec.tenisclub.dominio.model.TournamentStatus;
import com.zaitec.tenisclub.dominio.ports.in.StartTournamentUseCase;
import com.zaitec.tenisclub.dominio.ports.out.TournamentRepository;

@Service
public class StartTournamentUseCaseImpl implements StartTournamentUseCase {

    private final TournamentRepository tournamentRepository;
    private final TournamentBracketService bracketService;

    public StartTournamentUseCaseImpl(TournamentRepository tournamentRepository,
                                      TournamentBracketService bracketService) {
        this.tournamentRepository = tournamentRepository;
        this.bracketService = bracketService;
    }

    @Override
    public Tournament startTournament(String tournamentId) {
        // 1) Cargamos el torneo y validamos que exista.
        Tournament tournament = tournamentRepository.findById(tournamentId);
        if (tournament == null) {
            throw new TournamentNotFoundException("Torneo con id '" + tournamentId + "' no encontrado.");
        }

        // 2) Estados terminales no permiten reinicio.
        if (tournament.getStatus() == TournamentStatus.FINISHED || tournament.getStatus() == TournamentStatus.CANCELLED) {
            throw new TournamentConflictException("No se puede iniciar un torneo finalizado o cancelado.");
        }

        // 3) Solo admitimos estados previos al arranque.
        if (tournament.getStatus() != TournamentStatus.OPEN_REGISTRATION
                && tournament.getStatus() != TournamentStatus.REGISTRATION_CLOSED
                && tournament.getStatus() != TournamentStatus.WAITING_FOR_PLAYERS
                && tournament.getStatus() != TournamentStatus.SCHEDULED) {
            throw new TournamentConflictException("El torneo no esta en un estado valido para iniciar.");
        }

        // 4) Si no viene minimo explicito, usamos el maximo como umbral conservador.
        int minParticipants = tournament.getMinParticipants() != null
                ? tournament.getMinParticipants()
                : tournament.getMaxParticipants();

        // 5) No se inicia hasta cumplir la regla de participantes minimos.
        if (tournament.getParticipantCount() < minParticipants) {
            throw new TournamentBadRequestException("No se puede iniciar el torneo: no se alcanzo el minimo de participantes.");
        }

        // Solo generamos cuadro si aplica al tipo y todavia no existe.
        if (bracketService.supportsBracket(tournament.getType())
                && (tournament.getMatches() == null || tournament.getMatches().isEmpty())) {
            tournament.setMatches(bracketService.generateEliminationBracket(tournament));
        }

        tournament.setStatus(TournamentStatus.IN_PROGRESS);
        tournamentRepository.update(tournament);
        return tournament;
    }
}
