package com.zaitec.tenisclub.application.usecases;

import com.zaitec.tenisclub.dominio.exception.TournamentLeaveException;
import com.zaitec.tenisclub.dominio.exception.TournamentNotFoundException;
import com.zaitec.tenisclub.dominio.model.Tournament;
import com.zaitec.tenisclub.dominio.ports.in.LeaveTournamentUseCase;
import com.zaitec.tenisclub.dominio.ports.out.TournamentRepository;
import org.springframework.stereotype.Service;

@Service
public class LeaveTournamentUseCaseImpl implements LeaveTournamentUseCase {

    private final TournamentRepository tournamentRepository;

    public LeaveTournamentUseCaseImpl(TournamentRepository tournamentRepository) {
        this.tournamentRepository = tournamentRepository;
    }
    @Override
    public Tournament leave(String tournamentId, String userEmail){
        //Buscar el torneo
        Tournament tournament = tournamentRepository.findById(tournamentId);
        if( tournament == null){
            throw new TournamentNotFoundException("Torneo no encontrado");
        }
        //Ver si el usuario está en ese torneo
        if(tournament.getParticipants() == null || !tournament.getParticipants().contains(userEmail)) {
            throw new TournamentLeaveException("Usuario no inscrito en el torneo");
        }

        // AC1: Solo puede darse de baja si faltan más de 24h para el comienzo
        // Comparamos la fecha de inicio del torneo con la hora actual + 24h
        if(tournament.getStartDate().minusHours(24).isBefore(java.time.LocalDateTime.now())){
            throw new TournamentLeaveException("No se puede abandonar el torneo con menos de 24h de antelación");
        }

        //Eliminar usuario del torneo
        tournament.getParticipants().remove(userEmail);


        //Actualizar el torneo, dejando la plaza libre para que otro usuario se inscriba
        tournamentRepository.save(tournament);

        return tournament;
    }

}
