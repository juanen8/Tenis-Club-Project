package com.zaitec.tenisclub.infrastructure.out.persistence.mongo.adapters;

import java.util.Optional;

import org.springframework.stereotype.Component;

import com.zaitec.tenisclub.dominio.model.Booking;
import com.zaitec.tenisclub.dominio.ports.out.BookingRepository;
import com.zaitec.tenisclub.infrastructure.out.persistence.mongo.document.BookingDocument;
import com.zaitec.tenisclub.infrastructure.out.persistence.mongo.mappers.BookingMapper;
import com.zaitec.tenisclub.infrastructure.out.persistence.mongo.repository.BookingMongoRepository;

//Paso 9: Adapter (implementacion del puerto de salida)

//aqui se implementa la interfaz del infrastructure/mongo/ de dominio usando el repositorio de mongo/repository/BookingMongoRepository
// y el mapper para convertir entre el dominio y el documento de mongo
//desde mongo/repository/BookingMongoRepository se obtiene el documento de mongo y
// se convierte a dominio usando el mapper, y desde el dominio se convierte a
// mongo/document/Bookingdocument para guardarlo en mongo.

@Component
public class BookingMongoAdapter implements BookingRepository {

    private final BookingMongoRepository mongoRepository;
    private final BookingMapper mapper;

    public BookingMongoAdapter(BookingMongoRepository mongoRepository, BookingMapper mapper) {
        this.mongoRepository = mongoRepository;
        this.mapper = mapper;
    }

    @Override
    public Booking guardar(Booking Booking) {
        BookingDocument doc = mapper.toDocument(Booking);       // Dominio -> Documento
        BookingDocument savedDoc = mongoRepository.save(doc); // Guardar en MongoDB
        return mapper.toDomain(savedDoc);                  // Documento -> Dominio
    }
}
