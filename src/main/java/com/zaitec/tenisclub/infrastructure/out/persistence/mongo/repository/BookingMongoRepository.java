package com.zaitec.tenisclub.infrastructure.out.persistence.mongo.repository;

import java.util.Optional;
import java.util.List;

import org.springframework.data.mongodb.repository.MongoRepository;

import com.zaitec.tenisclub.infrastructure.out.persistence.mongo.document.BookingDocument;

public interface BookingMongoRepository extends MongoRepository<BookingDocument, String> {
     Optional<BookingDocument> findByUserEmail(String userEmail);
     Optional<BookingDocument> findByCourtName(String courtName);
     Optional<BookingDocument> findByDateAndStartTime(String date, String startTime);
     List<BookingDocument> findByCourtNameAndDate(String courtName, String date);
}