package com.zaitec.tenisclub.infrastructure.out.persistence.mongo.repository;

import java.util.Optional;

import org.springframework.data.mongodb.repository.MongoRepository;

import com.zaitec.tenisclub.infrastructure.out.persistence.mongo.document.CourtDocument;

//Paso 7 - Repositorio MongoDB (Spring Data)
//Interfaz.Hereda los métodos automaticamente de MongoBD. Crea los métodos sin implemntarlos
//la implementación se realiza en CourtMongoAdapter

public interface CourtMongoRepository extends MongoRepository<CourtDocument, String> {
    Optional<CourtDocument> findByName(String name);
    void deleteByName(String name);
}