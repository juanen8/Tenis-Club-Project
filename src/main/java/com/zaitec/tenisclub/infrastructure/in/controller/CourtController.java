package com.zaitec.tenisclub.infrastructure.in.controller;

import java.time.LocalDate;
import java.util.List;
import java.util.Map;

import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.zaitec.tenisclub.dominio.model.AvailabilityCalendar;
import com.zaitec.tenisclub.dominio.model.Court;
import com.zaitec.tenisclub.dominio.ports.in.AvailabilityCalendarUseCase;
import com.zaitec.tenisclub.dominio.ports.in.DeleteCourtUseCase;
import com.zaitec.tenisclub.dominio.ports.in.RegisterCourtUseCase;
import com.zaitec.tenisclub.dominio.ports.in.UpdateCourtUseCase;
import com.zaitec.tenisclub.infrastructure.in.controller.dto.CourtRequestDTO;
import com.zaitec.tenisclub.infrastructure.in.controller.dto.UpdateCourtRequestDTO;
import com.zaitec.tenisclub.infrastructure.out.persistence.dto.CourtResponseDTO;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.ExampleObject;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.ExampleObject;

//Paso 10. Controlador REST
//El controlador REST es la capa que expone nuestra API al mundo exterior. Es el punto
//de entrada de las peticiones HTTP. En este caso tenemos endpoints para crear,
//consultar disponibilidad, actualizar y eliminar pistas.

@RestController
@RequestMapping("/api/pistas")
public class CourtController {

        private final RegisterCourtUseCase registerCourtUseCase;// Inyectamos el caso de uso de registro para poder crear nuevas pistas
        private final AvailabilityCalendarUseCase availabilityCalendarUseCase;// Inyectamos el caso de uso para obtener el calendario de disponibilidad
        private final UpdateCourtUseCase updateCourtUseCase;// Inyectamos el caso de uso para actualizar una pista por su nombre
        private final DeleteCourtUseCase deleteCourtUseCase;// Inyectamos el caso de uso para eliminar una pista por su nombre

        // Constructor para inyectar los casos de uso a traves del constructor.
        // Esto nos permite usar la logica de negocio definida en application/usecases.
    public CourtController(
            RegisterCourtUseCase registerCourtUseCase,
            AvailabilityCalendarUseCase availabilityCalendarUseCase,
            UpdateCourtUseCase updateCourtUseCase,
            DeleteCourtUseCase deleteCourtUseCase
    ) {
        this.registerCourtUseCase = registerCourtUseCase;
        this.availabilityCalendarUseCase = availabilityCalendarUseCase;
        this.updateCourtUseCase = updateCourtUseCase;
        this.deleteCourtUseCase = deleteCourtUseCase;
    }

        // Del Court que entiende la BD a Court de nuestro dominio.
        // Endpoint protegido: solo ADMIN puede crear pistas.
    @PostMapping("/pistas")
    @Operation(summary = "Crear pista (solo ADMIN)")
    @SecurityRequirement(name = "bearerAuth")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "201", description = "Pista creada"),
            @ApiResponse(responseCode = "401", description = "Token no valido o ausente"),
            @ApiResponse(responseCode = "403", description = "Solo ADMIN puede crear pistas")
    })
    public ResponseEntity<CourtResponseDTO> crearCourt(@RequestBody CourtRequestDTO request) {
        // 1. DTO de entrada -> modelo de dominio.
        Court court = new Court(null, request.getName(), request.getType(), request.getCourtNumber());

        // 2. Ejecutar logica de negocio.
        Court nuevoCourt = registerCourtUseCase.registerCourt(court);

        // 3. Modelo de dominio -> DTO de salida.
        CourtResponseDTO response = new CourtResponseDTO(
                nuevoCourt.getId(),
                nuevoCourt.getName(),
                nuevoCourt.getType(),
                nuevoCourt.getCourtNumber()
        );

        // 4. Devolver respuesta con status 201 Created.
        return new ResponseEntity<>(response, HttpStatus.CREATED);
    }

    @GetMapping("/disponibilidad")@Operation(summary = "Obtener calendario de disponibilidad por fecha")
    @ApiResponses(value = {
            @ApiResponse(
                    responseCode = "200",
                    description = "Calendario de disponibilidad obtenido correctamente",
                    content = @Content(
                            examples = @ExampleObject( //Añado esto para que sea mejor el ejemplo de Swagger
                                    value = """
{
  "Pista Premium": [
    {
      "startTime": "08:00:00",
      "endTime": "09:00:00",
      "available": true,
      "status": "Disponible"
    },
    {
      "startTime": "09:00:00",
      "endTime": "10:00:00",
      "available": false,
      "status": "Ocupado"
    }
  ],
  "Pista Central": [
    {
      "startTime": "08:00:00",
      "endTime": "09:00:00",
      "available": true,
      "status": "Disponible"
    }
  ]
}
"""
                            )
                    )
            )
    })
    public ResponseEntity<Map<String, List<AvailabilityCalendar>>> getAvailability(
            @RequestParam("date") @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate date
    ) {
                // Llamamos al caso de uso para obtener la disponibilidad por fecha.
        var availability = availabilityCalendarUseCase.getAvailabilityCalendar(date);
        return new ResponseEntity<>(availability, HttpStatus.OK);
    }

        // Endpoint protegido: solo ADMIN puede editar pistas.
    
        //ACTUALIZAR PISTA
    @PutMapping("/{name}")// Recibimos el nombre de la pista a actualizar como path variable.
    @Operation(summary = "Actualizar pista (solo ADMIN)")// Documentamos el endpoint con Swagger/OpenAPI indicando que requiere autenticación y los posibles códigos de respuesta.
    @SecurityRequirement(name = "bearerAuth")// Indicamos que este endpoint requiere autenticación con JWT.
    @ApiResponses(value = {// Documentamos los posibles códigos de respuesta para este endpoint.
            @ApiResponse(responseCode = "200", description = "Pista actualizada"),
            @ApiResponse(responseCode = "401", description = "Token no valido o ausente"),
            @ApiResponse(responseCode = "403", description = "Solo ADMIN puede editar pistas"),
            @ApiResponse(responseCode = "404", description = "Pista no encontrada")
    })
    // Recibimos el nombre de la pista a actualizar como path variable y los datos actualizados en el body de la solicitud.
        public ResponseEntity<CourtResponseDTO> updateCourt(@PathVariable String name, @RequestBody UpdateCourtRequestDTO request) {
        
        // DTO de entrada -> modelo de dominio.
                int courtNumber = parseOptionalCourtNumber(request.getCourtNumber());
                Court courtToUpdate = new Court(null, request.getName(), request.getType(), courtNumber);
        Court updated = updateCourtUseCase.updateCourt(name, courtToUpdate);

        // Modelo de dominio -> DTO de salida.
        CourtResponseDTO response = new CourtResponseDTO(
                updated.getId(),
                updated.getName(),
                updated.getType(),
                updated.getCourtNumber()
        );

        return ResponseEntity.ok(response);
    }

        private int parseOptionalCourtNumber(String courtNumber) {
                if (courtNumber == null || courtNumber.isBlank()) {
                        return 0;
                }
                try {
                        return Integer.parseInt(courtNumber.trim());
                } catch (NumberFormatException ex) {
                        throw new IllegalArgumentException("El campo courtNumber debe ser numérico cuando se envía");
                }
        }

    // Endpoint protegido: solo ADMIN puede borrar pistas.

    //BORRAR PISTA
    @DeleteMapping("/{name}")// Recibimos el nombre de la pista a eliminar como path variable.
    @Operation(summary = "Eliminar pista (solo ADMIN)")// Documentamos el endpoint con Swagger/OpenAPI indicando que requiere autenticación y los posibles códigos de respuesta.
    @SecurityRequirement(name = "bearerAuth")// Indicamos que este endpoint requiere autenticación con JWT.
    @ApiResponses(value = {// Documentamos los posibles códigos de respuesta para este endpoint.
            @ApiResponse(responseCode = "204", description = "Pista eliminada"),
            @ApiResponse(responseCode = "401", description = "Token no valido o ausente"),
            @ApiResponse(responseCode = "403", description = "Solo ADMIN puede borrar pistas"),
            @ApiResponse(responseCode = "404", description = "Pista no encontrada")
    })
    // Recibimos el nombre de la pista a eliminar como path variable.
    public ResponseEntity<Void> deleteCourt(@PathVariable String name) {
                // Ejecutamos la eliminacion por nombre y devolvemos 204 No Content.
        deleteCourtUseCase.deleteCourt(name);
        return ResponseEntity.noContent().build();
    }
}
