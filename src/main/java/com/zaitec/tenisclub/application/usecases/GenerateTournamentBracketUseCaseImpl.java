package com.zaitec.tenisclub.application.usecases;

import org.springframework.stereotype.Service;

import com.zaitec.tenisclub.dominio.exception.TournamentConflictException;
import com.zaitec.tenisclub.dominio.exception.TournamentNotFoundException;
import com.zaitec.tenisclub.dominio.model.Tournament;
import com.zaitec.tenisclub.dominio.model.TournamentStatus;
import com.zaitec.tenisclub.dominio.ports.in.GenerateTournamentBracketUseCase;
import com.zaitec.tenisclub.dominio.ports.out.TournamentRepository;

@Service
public class GenerateTournamentBracketUseCaseImpl implements GenerateTournamentBracketUseCase {

    private final TournamentRepository tournamentRepository;
    private final TournamentBracketService bracketService;

    public GenerateTournamentBracketUseCaseImpl(TournamentRepository tournamentRepository,
                                                TournamentBracketService bracketService) {
        this.tournamentRepository = tournamentRepository;
        this.bracketService = bracketService;
    }

    @Override
    public Tournament generateBracket(String tournamentId) {
        // 1) Cargamos el torneo objetivo.
        Tournament tournament = tournamentRepository.findById(tournamentId);
        if (tournament == null) {
            throw new TournamentNotFoundException("Torneo con id '" + tournamentId + "' no encontrado.");
        }

        // Solo permitimos generar cuadro antes de arrancar para evitar inconsistencias de rondas en curso.
        if (tournament.getStatus() == TournamentStatus.IN_PROGRESS
                || tournament.getStatus() == TournamentStatus.FINISHED
                || tournament.getStatus() == TournamentStatus.CANCELLED) {
            throw new TournamentConflictException("No se puede generar el cuadro en el estado actual del torneo.");
        }

        // 2) Delegamos la logica de emparejamiento en un servicio dedicado.
        tournament.setMatches(bracketService.generateEliminationBracket(tournament));
        tournamentRepository.update(tournament);
        return tournament;
    }
}
