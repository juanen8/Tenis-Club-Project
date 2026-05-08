package com.zaitec.tenisclub.infrastructure.out.persistence.mongo.mappers;

import org.mapstruct.Mapper;

import com.zaitec.tenisclub.dominio.model.Booking;
import com.zaitec.tenisclub.infrastructure.out.persistence.mongo.document.BookingDocument;

//Paso 8. Mapper de MapStruct
//El mapper es el encargado de convertir entre el modelo de dominio/model/Booking
// y el modelo de persistencia.
//En este caso, entre dominio/model/Booking.java y infrastructure/mongo/document/BookingDocument.
// MapStruct es una libreria que nos ayuda a generar el codigo de mapeo de forma automática
//El componenteModel = "spring" es para que Spring pueda inyectar el mapper como un bean.
// De esta forma, podemos usarlo en nuestro repositorio para convertir entre el modelo de dominio y
// el modelo de persistencia.
//MapStruct genera el código de mapeo en tiempo de compilación, por lo que es muy eficiente y
// no tiene impacto en el rendimiento de la aplicación.
// Además, nos permite evitar errores de mapeo manual y hace que nuestro código sea más limpio y mantenible.
//El mapper tiene dos métodos: toDocument y toDomain.
// El primero convierte un Booking a un BookingDocument, y el segundo convierte un BookingDocument a un Booking.
// MapStruct se encarga de generar el código de mapeo de forma automática,
// por lo que no tenemos que escribirlo nosotros mismos.


@Mapper(componentModel = "spring")
public interface BookingMapper {
    BookingDocument toDocument(Booking booking);
    Booking toDomain(BookingDocument document);
}
