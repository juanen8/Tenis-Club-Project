package com.zaitec.tenisclub.infrastructure.in.controller;

import com.zaitec.tenisclub.dominio.ports.in.LoginUserUseCase;
import com.zaitec.tenisclub.infrastructure.in.controller.dto.LoginRequestDTO;
import com.zaitec.tenisclub.infrastructure.out.persistence.dto.LoginResponseDTO;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.zaitec.tenisclub.dominio.model.User;
import com.zaitec.tenisclub.dominio.ports.in.RegistrarUserUseCase;
import com.zaitec.tenisclub.infrastructure.in.controller.dto.UserRequestDTO;
import com.zaitec.tenisclub.infrastructure.out.persistence.dto.UserResponseDTO;


//Paso 10. Controlador REST
//El controlador REST es la capa que expone nuestra API al mundo exterior. Es el punto
//de entrada de las peticiones HTTP. En este caso, tenemos un endpoint para crear un nuevo usuario.


@RestController
@RequestMapping("/api/user")
public class UserController {

    private final RegistrarUserUseCase registrarUserUseCase;
    private final LoginUserUseCase loginUserUseCase;


    public UserController(RegistrarUserUseCase registrarUserUseCase, LoginUserUseCase loginUserUseCase) {
        this.registrarUserUseCase = registrarUserUseCase;


        this.loginUserUseCase = loginUserUseCase;
    }



    //Del user que entiende la BD a user de nuestro dominio
    @PostMapping("auth/register")
    public ResponseEntity<UserResponseDTO> crearUser(@RequestBody UserRequestDTO request) {
        
        //1. DTO de entrada -> Creamos a partir del DTO de entrada un usuario del dominio.
        //  El id se genera en la capa de persistencia, el role se asigna por defecto a "USER"
        
        User user = new User(null, request.getName(),request.getSurname(), request.getEmail(), request.getPassword(), request.getPhone(),null );
        
        // 2. Ejecutar logica de negocio-> Llamamos al caso de uso para crear el usuario, que 
        // nos devuelve el usuario creado con su id generado y ya guarduado en la base de datos.
        
        User nuevoUser = registrarUserUseCase.crearUser(user);

        //3. Modelo de dominio -> Creamos las respuesta DTO a partir del usuario del 
        // dominio. El DTO de respuesta es el que se va a devolver al cliente, y 
        // solo contiene los campos que queremos exponer (sin password).
        //Y crea el nuevo user con los nuevos datos que se han generado en la base de datos, como el id y el role.
        
        UserResponseDTO response = new UserResponseDTO(
                nuevoUser.getId(),
                nuevoUser.getName(),
                nuevoUser.getSurname(),
                nuevoUser.getEmail(),
                nuevoUser.getPhone(),
                nuevoUser.getRole()
        );
        
        // 4. Devolver respuesta con status 201 Created
        return new ResponseEntity<>(response, HttpStatus.CREATED);
    }
    
    @PostMapping("auth/login")
    public ResponseEntity<LoginResponseDTO> loginUser(@RequestBody LoginRequestDTO request){
        //Creamos un usuario a partir del request
     User userLogin= loginUserUseCase.loginUser(request.getEmail(), request.getPassword());
        //Lo traemos de la base d datos
      LoginResponseDTO responseDtO = new LoginResponseDTO(userLogin.getName(),userLogin.getSurname(), userLogin.getEmail());
      return new ResponseEntity<>(responseDtO,HttpStatus.OK);
      //obtenemos los campos para hacer el response

  }

}
