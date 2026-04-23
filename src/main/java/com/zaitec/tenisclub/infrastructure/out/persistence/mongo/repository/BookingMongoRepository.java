package com.zaitec.tenisclub.infrastructure.out.persistence.mongo.repository;

import java.util.Optional;

import org.springframework.data.mongodb.repository.MongoRepository;

import com.zaitec.tenisclub.infrastructure.out.persistence.mongo.document.BookingDocument;

//Paso 7 - Repositorio MongoDB (Spring Data)
//Interfaz.Hereda los métodos automaticamente de MongoBD. Crea los métodos sin implemntarlos
//la implementación se realiza en BookingMongoAdapter

public interface BookingMongoRepository extends MongoRepository<BookingDocument, String> {
     Optional<BookingDocument> findByUserEmail(String userId);   
}