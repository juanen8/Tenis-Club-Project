package com.zaitec.tenisclub.infrastructure.out.persistence.mongo.mappers;

import com.zaitec.tenisclub.dominio.model.Tournament;
import com.zaitec.tenisclub.dominio.model.Match;
import com.zaitec.tenisclub.infrastructure.out.persistence.mongo.document.TournamentDocument;
import com.zaitec.tenisclub.infrastructure.out.persistence.mongo.document.MatchDocument;

import org.mapstruct.Mapper;

@Mapper(componentModel = "spring")
public interface TournamentMapper {
    TournamentDocument toDocument(Tournament tournament);
    Tournament toDomain(TournamentDocument tournamentDocument);
    MatchDocument toMatchDocument(Match match);
    Match toMatchDomain(MatchDocument matchDocument);
}