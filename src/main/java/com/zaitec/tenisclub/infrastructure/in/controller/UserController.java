package com.zaitec.tenisclub.infrastructure.in.controller;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.zaitec.tenisclub.dominio.model.User;
import com.zaitec.tenisclub.dominio.ports.in.LoginUserUseCase;
import com.zaitec.tenisclub.dominio.ports.in.RegistrarUserUseCase;
import com.zaitec.tenisclub.infrastructure.in.controller.dto.LoginRequestDTO;// Importamos el servicio de JWT para generar tokens
import com.zaitec.tenisclub.infrastructure.in.controller.dto.UserRequestDTO;
import com.zaitec.tenisclub.infrastructure.out.persistence.dto.LoginResponseDTO;
import com.zaitec.tenisclub.infrastructure.out.persistence.dto.UserResponseDTO;
import com.zaitec.tenisclub.infrastructure.security.JwtService;


//Paso 10. Controlador REST
//El controlador REST es la capa que expone nuestra API al mundo exterior. Es el punto
//de entrada de las peticiones HTTP. En este caso, tenemos un endpoint para crear un nuevo usuario.


@RestController
@RequestMapping("/api/user")
public class UserController {

    private final RegistrarUserUseCase registrarUserUseCase;// Inyectamos el caso de uso de registro para poder crear nuevos usuarios en el endpoint de registro
    private final LoginUserUseCase loginUserUseCase;// Inyectamos el caso de uso de login para poder autenticar a los usuarios en el endpoint de login
    private final JwtService jwtService;// Inyectamos el servicio de JWT a través del constructor para poder generar tokens en el endpoint de login
   
<<<<<<< feature/Endpoint-POST-/pistas-con-validaciones,-control-de-rol

    public UserController(RegistrarUserUseCase registrarUserUseCase, LoginUserUseCase loginUserUseCase, JwtService jwtService) {// Constructor para inyectar los casos de uso y el servicio de JWT a través del constructor. 
                                                                                                                                //Esto nos permite usar la lógica de negocio definida en los casos de uso y generar tokens JWT para la autenticación.
        this.registrarUserUseCase = registrarUserUseCase;// Inyectamos el caso de uso de registro para poder crear nuevos usuarios en el endpoint de registro
=======

    public UserController(RegistrarUserUseCase registrarUserUseCase, LoginUserUseCase loginUserUseCase, JwtService jwtService) {// Constructor para inyectar los casos de uso y el servicio de JWT a través del constructor. 
                                                                                                                                //Esto nos permite usar la lógica de negocio definida en los casos de uso y generar tokens JWT para la autenticación.
        this.registrarUserUseCase = registrarUserUseCase;// Inyectamos el caso de uso de registro para poder crear nuevos usuarios en el endpoint de registro


>>>>>>> develop
        this.loginUserUseCase = loginUserUseCase;// Inyectamos el caso de uso de login para poder autenticar a los usuarios en el endpoint de login
        this.jwtService = jwtService;// Inyectamos el servicio de JWT a través del constructor para poder generar tokens en el endpoint de login
    }



    //Del user que entiende la BD a user de nuestro dominio
<<<<<<< feature/Endpoint-POST-/pistas-con-validaciones,-control-de-rol
    @PostMapping("/auth/register")
=======
    @PostMapping("auth/register")
>>>>>>> develop
    public ResponseEntity<UserResponseDTO> crearUser(@RequestBody UserRequestDTO request) {
        
        //1. DTO de entrada -> Creamos a partir del DTO de entrada un usuario del dominio.
        //  El id se genera en la capa de persistencia, el role se asigna por defecto a "USER"
        
        User user = new User(null, request.getName(),request.getSurname(), request.getEmail(), request.getPassword(), request.getPhone(),request.getRole() );
        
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
    
<<<<<<< feature/Endpoint-POST-/pistas-con-validaciones,-control-de-rol
    @PostMapping("/auth/login")
=======
    @PostMapping("auth/login")
>>>>>>> develop
    public ResponseEntity<LoginResponseDTO> loginUser(@RequestBody LoginRequestDTO request){
        //Creamos un usuario a partir del request
     User userLogin= loginUserUseCase.loginUser(
        request.getEmail(), request.getPassword());
        //Lo traemos de la base d datos

<<<<<<< feature/Endpoint-POST-/pistas-con-validaciones,-control-de-rol
      String token = jwtService.generateToken(userLogin.getEmail(), userLogin.getRole());
=======
      String token = jwtService.generateToken(userLogin.getEmail());
>>>>>>> develop

      LoginResponseDTO responseDtO = new LoginResponseDTO(
        userLogin.getName(),
        userLogin.getSurname(), 
        userLogin.getEmail(), 
        token);
      
      return new ResponseEntity<>(responseDtO,HttpStatus.OK);
      //obtenemos los campos para hacer el response

  }
    
}
