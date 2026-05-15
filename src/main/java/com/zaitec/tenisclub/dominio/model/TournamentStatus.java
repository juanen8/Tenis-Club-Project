package com.zaitec.tenisclub.dominio.model; // Enumeración que representa los posibles estados de un torneo de tenis.

public enum TournamentStatus {
    OPEN_REGISTRATION, // El torneo está abierto para inscripciones.
    IN_PROGRESS, // El torneo está en curso.
    FINISHED, // El torneo ha finalizado.
    CANCELLED, // El torneo ha sido cancelado.
    POSTPONED, // El torneo ha sido pospuesto.
    REGISTRATION_CLOSED, // Las inscripciones al torneo están cerradas.
    WAITING_FOR_PLAYERS, // El torneo está a la espera de jugadores.
    SCHEDULED, // El torneo está programado.
    COMPLETED, // El torneo ha sido completado.
    ABANDONED // El torneo ha sido abandonado.
}