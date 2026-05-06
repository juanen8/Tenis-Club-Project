package com.zaitec.tenisclub.infrastructure.out.persistence.mongo.repository;

import java.util.Optional;
import java.util.List;
import java.time.LocalDate;
import java.time.LocalTime;

import org.springframework.data.mongodb.repository.MongoRepository;

import com.zaitec.tenisclub.infrastructure.out.persistence.mongo.document.BookingDocument;

//Paso 7 - Repositorio MongoDB (Spring Data)
//Interfaz.Hereda los métodos automaticamente de MongoBD. Crea los métodos sin implemntarlos
//la implementación se realiza en BookingMongoAdapter

public interface BookingMongoRepository extends MongoRepository<BookingDocument, String> {
     //Optional<BookingDocument> findAllByUserEmailOrderByDateDescail(String userEmail);
     Optional<BookingDocument> findByCourtName(String courtName);
     Optional<BookingDocument> findByDateAndStartTime(LocalDate date, LocalTime startTime);
     List<BookingDocument> findByCourtNameAndDate(String courtName, LocalDate date);
     List<BookingDocument> findAllByUserEmailOrderByDateDesc(String userEmail);
}