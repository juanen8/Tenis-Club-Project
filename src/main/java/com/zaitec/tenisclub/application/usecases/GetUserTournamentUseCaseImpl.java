package com.zaitec.tenisclub.application.usecases;

import com.zaitec.tenisclub.dominio.model.Tournament;
import com.zaitec.tenisclub.dominio.ports.in.GetUserTournamentUseCase;
import com.zaitec.tenisclub.dominio.ports.out.TournamentRepository;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class GetUserTournamentUseCaseImpl implements GetUserTournamentUseCase {
    private final TournamentRepository tournamentRepository;

    public GetUserTournamentUseCaseImpl(TournamentRepository tournamentRepository) {
        this.tournamentRepository = tournamentRepository;
    }

    @Override
    public List<Tournament> getUserTournaments(String userEmail) {
        // Obtenemos los torneos donde el socio participó
        List<Tournament> history = tournamentRepository.findByParticipantEmail(userEmail);

        return history;
    }
}
