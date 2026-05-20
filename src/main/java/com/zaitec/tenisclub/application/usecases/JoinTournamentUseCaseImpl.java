package com.zaitec.tenisclub.application.usecases;

import java.util.ArrayList;

import org.springframework.stereotype.Service;

import com.zaitec.tenisclub.dominio.exception.TournamentJoinException;
import com.zaitec.tenisclub.dominio.exception.TournamentNotFoundException;
import com.zaitec.tenisclub.dominio.model.Tournament;
import com.zaitec.tenisclub.dominio.ports.in.JoinTournamentUseCase;
import com.zaitec.tenisclub.dominio.ports.out.TournamentRepository;


@Service
public class JoinTournamentUseCaseImpl implements JoinTournamentUseCase {

    private final TournamentRepository tournamentRepository;

    public JoinTournamentUseCaseImpl(TournamentRepository tournamentRepository){
        this.tournamentRepository = tournamentRepository;
    }

    @Override
    public Tournament join(String tournamentId, String userEmail){
        //Buscar el torneo
        Tournament tournament = tournamentRepository.findById(tournamentId);
        if( tournament == null){
            throw new TournamentNotFoundException("Torneo no encontrado");
        }
        if (tournament.getStatus() != null && tournament.getStatus() != com.zaitec.tenisclub.dominio.model.TournamentStatus.OPEN_REGISTRATION) {
            throw new TournamentJoinException("La inscripción ya está cerrada para este torneo");
        }

        //Ver si lista de participantes no esta vacía
        if(tournament.getParticipants() == null) {
            tournament.setParticipants(new ArrayList<>());
        }

        //AC2: Si el cuerpo está lleno, el sistema debe impedir la entrada y devolver un error 409 Conflict.
        if(tournament.getParticipants().size() >= tournament.getMaxParticipants()){
            tournament.setStatus(com.zaitec.tenisclub.dominio.model.TournamentStatus.REGISTRATION_CLOSED);
            tournamentRepository.update(tournament);
            throw new TournamentJoinException("El torneo ya está lleno y la inscripción se ha cerrado automáticamente");
        }
        //AC3: No se permite que un mismo socio se inscriba dos veces en el mismo torneo.
        if(tournament.getParticipants().contains(userEmail)){
            throw new TournamentJoinException("El usuario ya está inscrito en el torneo");
        }

        //Añadimos participante al torneo y guardamos el tournament
        tournament.getParticipants().add(userEmail);

        if (tournament.getParticipants().size() >= tournament.getMaxParticipants()) {
            tournament.setStatus(com.zaitec.tenisclub.dominio.model.TournamentStatus.REGISTRATION_CLOSED);
        }

        tournamentRepository.save(tournament);

        return tournament;
    }



}
