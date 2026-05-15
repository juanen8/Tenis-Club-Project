package com.zaitec.tenisclub.dominio.model; // Enumeración que representa los posibles tipos de torneo de tenis.

public enum TournamentType {
    ELIMINATORY, // El torneo se juega en formato de eliminación directa.
    LEAGUE, // El torneo se juega en formato de liga.
    MIXED, // El torneo es mixto.
    ROUND_ROBIN, // El torneo se juega en formato de ronda simple.
    SWISS, // El torneo se juega en formato suizo.
    DOUBLE_ELIMINATION, // El torneo se juega en formato de eliminación doble.
    SINGLE_ELIMINATION, // El torneo se juega en formato de eliminación simple.
    KNOCKOUT,
    TEAM, // El torneo es por equipos.
    INDIVIDUAL // El torneo es individual.
}