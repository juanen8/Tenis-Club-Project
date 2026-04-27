package com.zaitec.tenisclub.infrastructure.out.persistence.mongo.adapters;

import java.util.Optional;
import java.util.List;
import java.time.LocalDate;
import java.time.LocalTime;

import org.springframework.stereotype.Component;
import org.springframework.dao.DuplicateKeyException;

import com.zaitec.tenisclub.dominio.exception.BookingConflictException;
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
        try {
            BookingDocument doc = mapper.toDocument(Booking);       // Dominio -> Documento
            BookingDocument savedDoc = mongoRepository.save(doc); // Guardar en MongoDB
            return mapper.toDomain(savedDoc);                  // Documento -> Dominio
        } catch (DuplicateKeyException e) {
            throw new BookingConflictException("Franja ya reservada");// Si se lanza una excepción de clave duplicada, significa que ya existe una reserva para esa franja horaria, por lo que lanzamos una excepción personalizada de conflicto de reserva.
        }
    }

    @Override
    public Optional<Booking> buscarPorUserEmail(String userEmail) {
        return mongoRepository.findByUserEmail(userEmail)
                .map(mapper::toDomain);                    // Documento -> Dominio (si existe)
    }

    @Override   
    public Optional<Booking> buscarPorCourtName(String courtName) {
        return mongoRepository.findByCourtName(courtName)
                .map(mapper::toDomain);                    // Documento -> Dominio (si existe)
    }

    @Override
    public Optional<Booking> buscarPorDateAndTime(LocalDate date, LocalTime startTime) {
        return mongoRepository.findByDateAndStartTime(date, startTime)
                .map(mapper::toDomain);                    // Documento -> Dominio (si existe)
    }

    @Override
    public Optional<Booking> buscarPorisCourtOccupied(String courtName, LocalDate date, LocalTime startTime, LocalTime endTime) {
        List<BookingDocument> bookings = mongoRepository.findByCourtNameAndDate(courtName, date);

        return bookings.stream()
                .filter(booking -> startTime.isBefore(booking.getEndTime()) && endTime.isAfter(booking.getStartTime()))
                .findFirst()
                .map(mapper::toDomain);
    }

    @Override
    public boolean isCourtOccupied(String courtName, LocalDate date, LocalTime startTime, LocalTime endTime) {
        return buscarPorisCourtOccupied(courtName, date, startTime, endTime).isPresent();
    }
}
