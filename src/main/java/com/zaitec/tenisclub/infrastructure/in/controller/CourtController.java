package com.zaitec.tenisclub.infrastructure.in.controller;

import java.time.LocalDate;
import java.util.List;
import java.util.Map;

import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.zaitec.tenisclub.dominio.model.AvailabilityCalendar;
import com.zaitec.tenisclub.dominio.model.Court;
import com.zaitec.tenisclub.dominio.ports.in.AviailabilityCalendarUseCase;
import com.zaitec.tenisclub.dominio.ports.in.RegisterCourtUseCase;
import com.zaitec.tenisclub.infrastructure.in.controller.dto.CourtRequestDTO;
import com.zaitec.tenisclub.infrastructure.out.persistence.dto.CourtResponseDTO;

import io.swagger.v3.oas.annotations.Operation;



//Paso 10. Controlador REST
//El controlador REST es la capa que expone nuestra API al mundo exterior. Es el punto
//de entrada de las peticiones HTTP. En este caso, tenemos un endpoint para crear un nuevo usuario.


@RestController
@RequestMapping("/api/pistas")
public class CourtController {

    private final RegisterCourtUseCase registerCourtUseCase;// Inyectamos el caso de uso de registro para poder crear nuevos usuarios en el endpoint de registro
    private final AviailabilityCalendarUseCase availabilityCalendarUseCase;// Inyectamos el caso de uso para obtener el calendario de disponibilidad en el endpoint correspondiente

    public  CourtController(RegisterCourtUseCase registerCourtUseCase, AviailabilityCalendarUseCase availabilityCalendarUseCase) {// Constructor para inyectar los casos de uso y el servicio de JWT a través del constructor. 
                                                                                                                                //Esto nos permite usar la lógica de negocio definida en los casos de uso y generar tokens JWT para la autenticación.
        this.registerCourtUseCase = registerCourtUseCase;// Inyectamos el caso de uso de registro para poder crear nuevos usuarios en el endpoint de registro
        this.availabilityCalendarUseCase = availabilityCalendarUseCase;// Inyectamos el caso de uso para obtener el calendario de disponibilidad en el endpoint correspondiente
    }


    //Del Court que entiende la BD a Court de nuestro dominio
    @PostMapping("/pistas")
    public ResponseEntity<CourtResponseDTO> crearCourt(@RequestBody CourtRequestDTO request) {
        
        //1. DTO de entrada -> Creamos a partir del DTO de entrada un usuario del dominio.
        //  El id se genera en la capa de persistencia, el role se asigna por defecto a "Court"
        
        Court court = new Court(null, request.getName(),request.getType(), request.getCourtNumber());
        
        // 2. Ejecutar logica de negocio-> Llamamos al caso de uso para crear el usuario, que 
        // nos devuelve el usuario creado con su id generado y ya guarduado en la base de datos.
        
        Court nuevoCourt = registerCourtUseCase.registerCourt(court);

        //3. Modelo de dominio -> Creamos las respuesta DTO a partir del usuario del 
        // dominio. El DTO de respuesta es el que se va a devolver al cliente, y 
        // solo contiene los campos que queremos exponer (sin password).
        //Y crea el nuevo Court con los nuevos datos que se han generado en la base de datos, como el id y el role.
        
        CourtResponseDTO response = new CourtResponseDTO(
                nuevoCourt.getId(),
                nuevoCourt.getName(),
                nuevoCourt.getType(),
                nuevoCourt.getCourtNumber()
        );
        
        // 4. Devolver respuesta con status 201 Created
        return new ResponseEntity<>(response, HttpStatus.CREATED);
    }
    
    @GetMapping("/disponibilidad")// Endpoint para obtener el calendario de disponibilidad por fecha. Recibe la fecha como parámetro de consulta (query parameter) y devuelve un mapa con la disponibilidad de cada pista para esa fecha.

    @Operation(summary = "Obtener calendario de disponibilidad por fecha")// Anotación de Swagger para documentar el endpoint, indicando que su función es obtener el calendario de disponibilidad por fecha.

    public ResponseEntity<Map<String, List<AvailabilityCalendar>>> getAvailability(// Método para manejar las solicitudes GET al endpoint "/disponibilidad". Recibe la fecha como parámetro de consulta y devuelve un ResponseEntity con un mapa que contiene la disponibilidad de cada pista para esa fecha.
            
            // @RequestParam se utiliza para indicar que el parámetro "date" se obtiene de la consulta de la URL, y @DateTimeFormat se usa para especificar el formato de la fecha (en este caso, ISO.DATE) para que Spring pueda convertir correctamente el valor recibido en un objeto LocalDate.
            @RequestParam("date") @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate date) {
        
        // Llamamos al caso de uso para obtener el calendario de disponibilidad para la fecha especificada, lo que nos devuelve un mapa donde la clave es el nombre de la pista y el valor es una lista de objetos AvailabilityCalendar que representan la disponibilidad en diferentes horarios.
        var availability = availabilityCalendarUseCase.getAvailabilityCalendar(date);
        
        return new ResponseEntity<>(availability, HttpStatus.OK);
    }
}

