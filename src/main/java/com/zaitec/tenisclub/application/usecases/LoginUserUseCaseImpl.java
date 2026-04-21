package com.zaitec.tenisclub.application.usecases;


import com.zaitec.tenisclub.dominio.exception.LoginUserException;
import com.zaitec.tenisclub.dominio.ports.in.LoginUserUseCase;
import com.zaitec.tenisclub.dominio.ports.out.UserRepository;
import com.zaitec.tenisclub.dominio.model.User;
import org.springframework.stereotype.Service;

@Service
public class LoginUserUseCaseImpl implements LoginUserUseCase {

    private final UserRepository userRepository;

    public LoginUserUseCaseImpl(UserRepository userRepository) {
        this.userRepository = userRepository;
    }

    // Comprobación de si el email existe o no en la base de datos
    //comprobando si así si ese usuario esta registrado o no
    @Override
    public User loginUser(String email, String password){
      if(userRepository.buscarPorEmail(email).isPresent()){
            //Comprobar contraseña
          if(userRepository.comprobarPassword(email, password)){
               return userRepository.loginOk(email, password);
          }
          //Contraseña incorrecta o no coincide con ese usuario
          else{
              throw new LoginUserException("Credenciales inválidas");
          }

      }
      else{
          // Lanza excepción de que ese email no esta registrado o contraseña incorrecta
          throw new LoginUserException("Credenciales inválidas");
        }
    }

}
