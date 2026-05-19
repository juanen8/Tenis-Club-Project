package com.zaitec.tenisclub.dominio.ports.in;

import com.zaitec.tenisclub.dominio.model.Tournament;

import java.util.List;

//Consultar torneos del historial del socio
public interface GetUserTournamentUseCase {

    //Recibe el email del socio y devuelve una lista de torneos en los que ha participado
    List<Tournament> getUserTournaments(String userEmail);
}
