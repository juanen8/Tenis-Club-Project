package com.zaitec.tenisclub.application.usecases;

import org.springframework.stereotype.Service;

import com.zaitec.tenisclub.dominio.exception.TournamentNotFoundException;
import com.zaitec.tenisclub.dominio.model.Tournament;
import com.zaitec.tenisclub.dominio.ports.in.DeleteTournamentUseCase;
import com.zaitec.tenisclub.dominio.ports.out.TournamentRepository;

@Service
public class DeleteTournamentUseCaseImpl implements DeleteTournamentUseCase {

    private final TournamentRepository tournamentRepository;// Repositorio de torneos para validar existencia y eliminar

    public DeleteTournamentUseCaseImpl(TournamentRepository tournamentRepository) {
        this.tournamentRepository = tournamentRepository;
    }

    @Override
    public void deleteTournament(String id) {
        // Validamos primero que el torneo exista para evitar eliminar IDs inexistentes
        findTournamentById(id);
        tournamentRepository.deleteById(id);
    }

    @Override
    public Tournament findTournamentById(String id) {
        // Recupera un torneo por ID o lanza excepción si no existe.
        Tournament tournament = tournamentRepository.findById(id);
        if (tournament == null) {
            throw new TournamentNotFoundException("Torneo con id '" + id + "' no encontrado.");
        }
        return tournament;
    }
}
    
