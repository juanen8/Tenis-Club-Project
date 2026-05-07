package com.zaitec.tenisclub.infrastructure.in.controller;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.zaitec.tenisclub.dominio.model.Booking;
import com.zaitec.tenisclub.dominio.ports.in.CancelBookingUseCase;
import com.zaitec.tenisclub.dominio.ports.in.CreateBookingUseCase;
import com.zaitec.tenisclub.dominio.ports.in.GetBookingUseCase;
import com.zaitec.tenisclub.infrastructure.in.controller.dto.BookingRequestDTO;
import com.zaitec.tenisclub.infrastructure.out.persistence.dto.BookingResponseDTO;

import io.swagger.v3.oas.annotations.Operation;

//Paso 10. Controlador REST
//El controlador REST es la capa que expone nuestra API al mundo exterior. Es el punto
//de entrada de las peticiones HTTP. En este caso, tenemos un endpoint para crear un nuevo usuario.


@RestController
@RequestMapping("api/auth")
public class BookingController {

    private final CreateBookingUseCase createBookingUseCase;// Inyectamos el caso de uso de creación para poder crear nuevas reservas en el endpoint de creación
    private final GetBookingUseCase getBookingUseCase;
    private final CancelBookingUseCase cancelBookingUseCase;

    public BookingController(CreateBookingUseCase createBookingUseCase,
                             GetBookingUseCase getBookingUseCase,
                             CancelBookingUseCase cancelBookingUseCase) {// Constructor para inyectar los casos de uso y el servicio de JWT a través del constructor.
        //Esto nos permite usar la lógica de negocio definida en los casos de uso y generar tokens JWT para la autenticación.
        this.createBookingUseCase = createBookingUseCase;// Inyectamos el caso de uso de creación para poder crear nuevas reservas en el endpoint de creación
        this.getBookingUseCase = getBookingUseCase;
        this.cancelBookingUseCase = cancelBookingUseCase;
    }


    //Del Booking que entiende la BD a Booking de nuestro dominio
    @Operation(summary = "Crear una reserva de pista")
    @PostMapping("/booking")// Endpoint para crear una nueva reserva. Recibe un DTO de solicitud con los datos necesarios para crear la reserva, y devuelve un DTO de respuesta con los datos de la reserva creada.
    public ResponseEntity<BookingResponseDTO> crearBooking(@RequestBody BookingRequestDTO request) {

        //1. DTO de entrada -> Creamos a partir del DTO de entrada un usuario del dominio.
        //  El id se genera en la capa de persistencia, el role se asigna por defecto a "Booking"

        Booking booking = new Booking(null, request.getCourtName(), null, request.getDate(), request.getStartTime(), request.getEndTime(), null);

        // 2. Ejecutar logica de negocio-> Llamamos al caso de uso para crear el usuario, que
        // nos devuelve el usuario creado con su id generado y ya guarduado en la base de datos.

        Booking nuevoBooking = createBookingUseCase.execute(booking);

        //3. Modelo de dominio -> Creamos las respuesta DTO a partir del usuario del
        // dominio. El DTO de respuesta es el que se va a devolver al cliente, y
        // solo contiene los campos que queremos exponer (sin password).
        //Y crea el nuevo Booking con los nuevos datos que se han generado en la base de datos, como el id y el role.

        BookingResponseDTO response = new BookingResponseDTO(
                nuevoBooking.getId(),
                nuevoBooking.getCourtName(),
                nuevoBooking.getUserEmail(),
                nuevoBooking.getDate(),
                nuevoBooking.getStartTime(),
                nuevoBooking.getEndTime(),
                nuevoBooking.getStatus()
        );

        // 4. Devolver respuesta con status 201 Created
        return new ResponseEntity<>(response, HttpStatus.CREATED);
    }

    // Endpoint para obtener las reservas del usuario logueado
    @Operation(summary = "Obtener reservas del usuario autenticado")
    @GetMapping("/getBooking")
    public ResponseEntity<List<BookingResponseDTO>> getMyBookings() {

        List<Booking> bookings = getBookingUseCase.getMyBooking();

        List<BookingResponseDTO> response = bookings.stream()
                .map(b -> new BookingResponseDTO(
                        b.getId(),
                        b.getCourtName(),
                        b.getUserEmail(),
                        b.getDate(),
                        b.getStartTime(),
                        b.getEndTime(),
                        b.getStatus()
                ))
                .toList();

        return ResponseEntity.ok(response);
    }

    // Endpoint para cancelar una reserva mediante su id
    @Operation(summary = "Cancelar una reserva")
    @DeleteMapping("/cancelBooking/{id}")
    public ResponseEntity<Void> cancelBooking(@PathVariable("id") String id) {

        cancelBookingUseCase.cancelBooking(id);

        return ResponseEntity.noContent().build();
    }
}