package com.zaitec.tenisclub.infrastructure.out.persistence.mongo.repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.mongodb.repository.MongoRepository;

import com.zaitec.tenisclub.infrastructure.out.persistence.mongo.document.BookingDocument;

//Paso 7 - Repositorio MongoDB (Spring Data)
//Interfaz.Hereda los métodos automaticamente de MongoBD. Crea los métodos sin implemntarlos
//la implementación se realiza en BookingMongoAdapter

public interface BookingMongoRepository extends MongoRepository<BookingDocument, String> {
     List<BookingDocument> findAllByUserEmailOrderByDateDesc(String userEmail);
     Optional<BookingDocument> findByCourtName(String courtName);
     Optional<BookingDocument> findByDateAndStartTime(String date, String startTime);
     List<BookingDocument> findByCourtNameAndDate(String courtName, String date);
     void deleteAllByUserEmail(String userEmail);
}