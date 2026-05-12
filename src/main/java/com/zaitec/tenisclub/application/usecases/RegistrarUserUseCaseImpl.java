package com.zaitec.tenisclub.application.usecases;

import org.springframework.security.crypto.password.PasswordEncoder;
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
    private final PasswordEncoder passwordEncoder;

    public RegistrarUserUseCaseImpl(UserRepository userRepository, PasswordEncoder passwordEncoder) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
    }

    /*
     * Esta es nuestra logica de negocio
     * Para respetar el contrato de APIS, el name, email, password y phone son
     * obligatorios, el email debe tener un formato valido y no puede repetirse en
     * la base de datos, el name solo puede contener letras
     */
    @Override
    public User crearUser(User user) {

        // En vez de usar RuntimeException, hemos creado la excepción UserBadResquest
        // que hace referencia a los errores de los datos que pasa el usuario. Cuando un
        // dato es incorrecto lanza la excepción
        // UserBadRequest, y esta lee el mensaje (message) de la UserBadRequest del caso
        // (ejem: El nombre es obligatorio.)

        // Nota 2: Revisar la expresión regular de la contraseña.

        if (user.getName() == null || user.getName().isBlank()) {
            throw new UserBadRequest("El nombre es obligatorio");
        }

        if (user.getSurname() == null || user.getSurname().isBlank()) {
            throw new UserBadRequest("El apellido es obligatorio");
        }

        if (!user.getName().matches("^[A-Za-zÁÉÍÓÚáéíóúÑñ]+(?:[ -][A-Za-zÁÉÍÓÚáéíóúÑñ]+)*$")) {
            throw new UserBadRequest("El nombre solo puede contener letras y espacios entre palabras");
        }

        if (!user.getSurname().matches("^[A-Za-zÁÉÍÓÚáéíóúÑñ]+(?:[ -][A-Za-zÁÉÍÓÚáéíóúÑñ]+)*$")) {
            throw new UserBadRequest("Los apellidos solo puede contener letras, espacios entre palabras, tildes y guiones");
        }

        if (user.getEmail() == null || user.getEmail().isBlank()) {
            throw new UserBadRequest("El email es obligatorio");
        }

        // Cambio reciente, no recogia que despues del @hotmail, gmail, etc, se podia
        // poner un punto y mas letras (ejemplo: .com, .es, .net...)
        if (!user.getEmail().matches("^[a-zA-Z0-9.%+-]+@[a-zA-Z0-9.-]+\\.[a-zA-Z]{2,6}$")) {// El email debe de seguir
                                                                                            // el formato de letras,
                                                                                            // numeros, puntos, guiones,
                                                                                            // etc, seguido de una @,
                                                                                            // seguido de letras y
                                                                                            // numeros, seguido de un
                                                                                            // punto y entre 2 y 6
                                                                                            // letras (ejemplo: .com,
                                                                                            // .es...)
            throw new UserBadRequest("El email no tiene un formato válido");
        }

        if (user.getPassword() == null || user.getPassword().isBlank()) {
            throw new UserBadRequest("La contraseña es obligatoria");
        }
        // La contraseña debe tener entre 8 y 20 caracteres e incluir al menos una
        // letra, un número y un carácter especial (@$!%*?&.-)//Modificado
        if (!user.getPassword().matches("^(?=.*[A-ZZa-z])(?=.*\\d)(?=.*[@$!%*?&.\\-]).{8,20}$")) {
            throw new UserBadRequest(
                    "La contraseña debe tener entre 8 y 20 caracteres e incluir al menos una letra, un número y un carácter especial");
        }

        if (user.getPhone() == null || user.getPhone().isBlank()) {
            throw new UserBadRequest("El teléfono es obligatorio");
        }

        if (!user.getPhone().matches("^\\+?[0-9]{9,15}$")) {
            throw new UserBadRequest("El teléfono debe tener entre 9 y 15 dígitos");
        }
        // Verificar si ya existe un usuario con mismo email
        // Si existe lanzamos UserAlreadyExistsException que el GlobalExceptionHandler
        // cogerá y devolverá un 409 Conflict al cliente
        if (userRepository.buscarPorEmail(user.getEmail()).isPresent()) {
            throw new UserAlreadyExistsException("Ya existe un usuario con el email: " + user.getEmail());
        }

        // Encriptamos la contraseña antes de guardar
        user.setPassword(passwordEncoder.encode(user.getPassword()));

        // Asignar rol por defecto forzando a que el rol sea "Socio" para todos los
        // usuarios que se registren, independientemente de lo que envíe el cliente en
        // la petición
        user.setRole("socio");
        return userRepository.guardar(user);

    }
}
