package com.zaitec.tenisclub.dominio.ports.in;

import com.zaitec.tenisclub.dominio.model.Tournament;

public interface LeaveTournamentUseCase {


     /* @param tournamentId ID del torneo
      * @param userEmail Email del socio que se da de baja
      * @return El torneo actualizado
     */
    Tournament leave(String tournamentId, String userEmail);
}
