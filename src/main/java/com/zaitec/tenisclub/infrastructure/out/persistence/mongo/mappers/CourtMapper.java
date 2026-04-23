package com.zaitec.tenisclub.infrastructure.out.persistence.mongo.mappers;

import org.mapstruct.Mapper;

import com.zaitec.tenisclub.dominio.model.Court;
import com.zaitec.tenisclub.infrastructure.out.persistence.mongo.document.CourtDocument;

//Paso 8. Mapper de MapStruct
//El mapper es el encargado de convertir entre el modelo de dominio/model/Court
// y el modelo de persistencia.
//En este caso, entre dominio/model/Court.java y infrastructure/mongo/document/CourtDocument.
// MapStruct es una libreria que nos ayuda a generar el codigo de mapeo de forma automática
//El componenteModel = "spring" es para que Spring pueda inyectar el mapper como un bean.
// De esta forma, podemos usarlo en nuestro repositorio para convertir entre el modelo de dominio y
// el modelo de persistencia.
//MapStruct genera el código de mapeo en tiempo de compilación, por lo que es muy eficiente y
// no tiene impacto en el rendimiento de la aplicación.
// Además, nos permite evitar errores de mapeo manual y hace que nuestro código sea más limpio y mantenible.
//El mapper tiene dos métodos: toDocument y toDomain.
// El primero convierte un Court a un CourtDocument, y el segundo convierte un CourtDocument a un Court.
// MapStruct se encarga de generar el código de mapeo de forma automática,
// por lo que no tenemos que escribirlo nosotros mismos.


@Mapper(componentModel = "spring")
public interface CourtMapper {
    CourtDocument toDocument(Court court);
    Court toDomain(CourtDocument document);
}
