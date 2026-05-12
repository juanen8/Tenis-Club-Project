package com.zaitec.tenisclub.infrastructure.out.persistence.mongo.adapters;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;
import java.util.Optional;

import org.springframework.dao.DuplicateKeyException;
import org.springframework.stereotype.Component;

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
    public Booking guardar(Booking Booking) {// El método guardar es el encargado de guardar una nueva reserva en la base de datos. Recibe un objeto Booking del dominio, lo convierte a un BookingDocument para guardarlo en MongoDB, y luego convierte el documento guardado de vuelta a un objeto Booking del dominio para devolverlo. Si se produce una excepción de clave duplicada (DuplicateKeyException) al intentar guardar el documento, se lanza una excepción personalizada de conflicto de reserva (BookingConflictException) para indicar que ya existe una reserva para esa franja horaria.
        try {
            BookingDocument doc = mapper.toDocument(Booking);       // Dominio -> Documento
            doc.setId(buildSlotId(Booking));// Generar un ID único basado en la pista, fecha y hora para evitar solapamientos
            BookingDocument savedDoc = mongoRepository.save(doc); // Guardar en MongoDB
            return mapper.toDomain(savedDoc);                  // Documento -> Dominio
        } catch (DuplicateKeyException e) {
            throw new BookingConflictException("Franja ya reservada");// Si se lanza una excepción de clave duplicada, significa que ya existe una reserva para esa franja horaria, por lo que lanzamos una excepción personalizada de conflicto de reserva.
        }
    }

    private String buildSlotId(Booking booking) {// Método para construir un ID único basado en la pista, fecha y hora de inicio de la reserva. Esto se utiliza para garantizar que no se puedan crear reservas solapadas para la misma pista, fecha y hora.
        return String.format("%s|%s|%s",// Construimos el ID concatenando el nombre de la pista, la fecha y la hora de inicio, separados por un delimitador (en este caso, "|"). Esto garantiza que cada combinación de pista, fecha y hora de inicio tenga un ID único.
                booking.getCourtName().trim().toLowerCase(),// El nombre de la pista se normaliza eliminando espacios y convirtiendo a minúsculas para evitar problemas de formato que puedan causar colisiones de ID.
                booking.getDate(),// La fecha de la reserva se incluye tal cual, ya que es parte de la clave única.
                booking.getStartTime());// La hora de inicio de la reserva también se incluye tal cual, ya que es parte de la clave única.
    }

    @Override
    public Optional<Booking> buscarPorUserEmail(String userEmail) {
        return mongoRepository.findAllByUserEmailOrderByDateDesc(userEmail)
                .stream()
                .findFirst()
                .map(mapper::toDomain);
    }

    // Obtener las reservas de usuario
    @Override
    public List<Booking> findAllByUserEmailOrderByDateDescail(String userEmail) {
        return mongoRepository.findAllByUserEmailOrderByDateDesc(userEmail)
                .stream()
                .map(mapper::toDomain)                    // Documento -> Dominio
                .toList();
    }

    @Override   
    public Optional<Booking> buscarPorCourtName(String courtName) {
        return mongoRepository.findByCourtName(courtName)
                .map(mapper::toDomain);                    // Documento -> Dominio (si existe)
    }

    @Override
    public Optional<Booking> buscarPorDateAndTime(LocalDate date, LocalTime startTime) {
        return mongoRepository.findByDateAndStartTime(date.toString(), startTime.toString())
                .map(mapper::toDomain);
    }

    @Override
    public Optional<Booking> buscarPorisCourtOccupied(String courtName, LocalDate date, LocalTime startTime, LocalTime endTime) {
        List<BookingDocument> bookings = mongoRepository.findByCourtNameAndDate(courtName, date.toString());

        return bookings.stream()
                .filter(booking ->
                        !"CANCELLED".equalsIgnoreCase(booking.getStatus())
                                && startTime.isBefore(LocalTime.parse(booking.getEndTime()))
                                && endTime.isAfter(LocalTime.parse(booking.getStartTime())))
                .findFirst()
                .map(mapper::toDomain);
    }

    @Override
    public boolean isCourtOccupied(String courtName, LocalDate date, LocalTime startTime, LocalTime endTime) {
        return buscarPorisCourtOccupied(courtName, date, startTime, endTime).isPresent();
    }


    @Override
    public Optional<Booking> findById(String id) {
        return mongoRepository.findById(id)
                .map(mapper::toDomain);
    }

    @Override
    public void deleteById(String id) {
        mongoRepository.deleteById(id);
    }

    @Override
    public void deleteByUserEmail(String userEmail) {
        mongoRepository.deleteAllByUserEmail(userEmail);
    }

}