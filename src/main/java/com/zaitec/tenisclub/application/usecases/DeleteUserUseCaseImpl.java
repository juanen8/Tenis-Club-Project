package com.zaitec.tenisclub.application.usecases;

import com.zaitec.tenisclub.dominio.exception.DeleteUseCase;
import com.zaitec.tenisclub.dominio.model.User;
import com.zaitec.tenisclub.dominio.ports.in.DeleteUserUseCase;
import com.zaitec.tenisclub.dominio.ports.out.UserRepository;
import org.springframework.stereotype.Service;
//import org.springframework.http.HttpStatus; EN UN FUTURO IMPLEMENTAR RESPUESTA DE LA API STATUS(??
//Añadir en un futuro si el socio tiene reservas, denegar y comprobar

//Servicios  la aplicación para que lo reconozca el Swagger
@Service
public class DeleteUserUseCaseImpl implements DeleteUserUseCase {

    private final UserRepository userRepository;

    //Al buscar el usuario en userRepository, ejerce la método DELETE
    //Constructor de userRepository
    public DeleteUserUseCaseImpl(UserRepository userRepository) {
        this.userRepository = userRepository;
    }
    //Creo la estructura
    @Override
    public void deleteUser(String email, String password) {

        //Pide los datos y hace la comprobación de si existe o no el usuario antes de proceder
        //al método. Si existe prosigue, sino lo marca como no encontrado, y lo mismo con contraseña incorrecta.
        User user = userRepository.buscarPorEmail(email)
                .orElseThrow(() -> new DeleteUseCase("Usuario no encontrado"));

        if (!user.getPassword().equals(password)) {
            throw new DeleteUseCase("Contraseña incorrecta");
        }
        //Por motivos legales (RGPD), el usuario no se elimina físicamente de la base
        // de datos, sino que sus datos personales se anonimizan. Este proceso se conoce
        // como "soft delete" o borrado lógico.

        user.setName("Deleted"); //Sobrescribe usuario
        user.setSurname("Deleted"); //Sobrescribe apellido
        user.setEmail("deleted_" + email + "@deleted.com"); //Anonimiza correo
        user.setPhone("000000000");//Sobreescribe número)
        userRepository.guardar(user); //Guarda el usuario modificado
    }
}