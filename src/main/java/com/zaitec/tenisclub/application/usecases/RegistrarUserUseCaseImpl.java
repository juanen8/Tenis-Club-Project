package com.zaitec.tenisclub.application.usecases;

import org.springframework.stereotype.Service;

import com.zaitec.tenisclub.dominio.exception.UserAlreadyExistsException;
import com.zaitec.tenisclub.dominio.exception.UserBadRequest;
import com.zaitec.tenisclub.dominio.model.User;
import com.zaitec.tenisclub.dominio.ports.in.RegistrarUserUseCase;
import com.zaitec.tenisclub.dominio.ports.out.UserRepository;
//Paso 4 - Implementacion del caso de uso
//El service dice a Spring que cree un objeto de esta clase al arrancar la aplicacíon
//Implementa el interfaz RegistrarUserUseCase
//para hacer el override de crearUser, haceos la implementación
//hacemos una variable UserRepository para poder comunicar lo que tenemos que
//utilizar en la base de datos, pero no el como, eso es en el
//UserMongoAdapter.
//En esta carpeta tendremos que crear todos los demás casos de uso
@Service
public class RegistrarUserUseCaseImpl implements RegistrarUserUseCase {

    private final UserRepository userRepository;

    public RegistrarUserUseCaseImpl(UserRepository userRepository) {
        this.userRepository = userRepository;
    }

    /*Esta es nuestra logica de negocio
    Para respetar el contrato de APIS, el name, email, password y phone son obligatorios, el email debe tener un formato valido y no puede repetirse en la base de datos, el name solo puede contener letras
    */
    @Override
    public User crearUser(User user) {

        //En vez de usar RuntimeException, hemos creado la excepción UserBadResquest que hace referencia a los errores de los datos que pasa el usuario. Cuando un dato es incorrecto lanza la excepción
        //UserBadRequest, y esta lee el mensaje (message) de la UserBadRequest del caso (ejem: El nombre es obligatorio.)

        //Nota 2: Revisar la expresión regular de la contraseña.

        if (user.getName() == null || user.getName().isBlank()) {
            throw new UserBadRequest("El nombre es obligatorio");
        }

        if (user.getSurname() == null || user.getSurname().isBlank()) {
            throw new UserBadRequest("El apellido es obligatorio");
        }
     
        if (!user.getName().matches ("^[A-Za-zÁÉÍÓÚáéíóúÑñ]+$")) {
            throw new UserBadRequest("El nombre solo puede contener letras");
        }

        if (user.getEmail() == null || user.getEmail().isBlank()) {
                throw new UserBadRequest("El email es obligatorio");
            }
        
        if (!user.getEmail().matches("^[a-zA-Z0-9._%+-]+@[a-zA-Z0-9.-]+\\.[a-zA-Z]{2,6}$")) {// Expresión regular para validar el formato del email, guarda cualquier combinación de letras, números y caracteres especiales antes del @, seguido de un dominio con letras y números, y una extensión de 2 a 6 letras.
                 throw new UserBadRequest("El email no tiene un formato válido");
            }
            

        if (user.getPassword() == null || user.getPassword().isBlank()) {
                throw new UserBadRequest("La contraseña es obligatoria");
            }
            
        if (!user.getPassword().matches("^(?=.*[A-Z-a-z])(?=.*\\d)(?=.*[@$!%*?&._\\-]).{8,20}$")) {
                throw new UserBadRequest("La contraseña debe tener entre 8 y 20 caracteres e incluir al menos una letra, un número y un carácter especial");
            }

        if (user.getPhone() == null || user.getPhone().isBlank()) {
                throw new UserBadRequest("El teléfono es obligatorio");
            }

        if (!user.getPhone().matches("^[0-9]{9}$")) {
                throw new UserBadRequest("El teléfono debe tener 9 dígitos ");
            }
        //Verificar si ya existe un usuario con mismo email
        //Si existe lanzamos UserAlreadyExistsException que el GlobalExceptionHandler cogerá y devolverá un 409 Conflict al cliente
        if (userRepository.buscarPorEmail(user.getEmail()).isPresent()) {
            throw new UserAlreadyExistsException("Ya existe un usuario con el email: " + user.getEmail());
        }

        //Asignar rol por defecto
        user.setRole("Socio");
        return userRepository.guardar(user);

    }
}
