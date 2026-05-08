package com.zaitec.tenisclub.application.usecases;


import org.springframework.stereotype.Service;

import com.zaitec.tenisclub.dominio.exception.CourtAlreadyExistsException;
import com.zaitec.tenisclub.dominio.model.Court;
import com.zaitec.tenisclub.dominio.ports.in.RegisterCourtUseCase;
import com.zaitec.tenisclub.dominio.ports.out.CourtRepository;


@Service
public class RegisterCourtUseCaseImpl implements RegisterCourtUseCase {

    private final CourtRepository courtRepository;// Repositorio para persistir y validar pistas


    public RegisterCourtUseCaseImpl(CourtRepository courtRepository) {
        this.courtRepository = courtRepository;
    }

    @Override
    public Court registerCourt(Court court) {
        // Validaciones de entrada
        if (court.getName() == null || court.getName().isEmpty() || !court.getName().matches("^[a-zA-Z0-9 ]+$")) {
            throw new IllegalArgumentException("El nombre del court es obligatorio y tiene que ser un texto ");
        }

        if (court.getType() == null || court.getType().isEmpty()) {
            throw new IllegalArgumentException("El tipo del court es obligatorio");
        }

        if (court.getCourtNumber() <= 0) {
            throw new IllegalArgumentException("El número de pista debe ser un valor positivo");
        }

        if (courtRepository.buscarPorNombre(court.getName()).isPresent()) {
            throw new CourtAlreadyExistsException("Ya existe un court con el nombre: " + court.getName());
        }

        // Persistimos la pista una vez superadas las validaciones
        return courtRepository.guardar(court);
    }
}

