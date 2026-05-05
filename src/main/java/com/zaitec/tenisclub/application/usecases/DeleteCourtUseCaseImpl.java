package com.zaitec.tenisclub.application.usecases;

import org.springframework.stereotype.Service;

import com.zaitec.tenisclub.dominio.exception.CourtNotFoundException;
import com.zaitec.tenisclub.dominio.model.Court;
import com.zaitec.tenisclub.dominio.ports.in.DeleteCourtUseCase;
import com.zaitec.tenisclub.dominio.ports.out.CourtRepository;

@Service
public class DeleteCourtUseCaseImpl implements DeleteCourtUseCase {

    private final CourtRepository courtRepository;// Repositorio de pistas para validar existencia y eliminar

    public DeleteCourtUseCaseImpl(CourtRepository courtRepository) {
        this.courtRepository = courtRepository;
    }

    @Override
    public void deleteCourt(String name) {
        // Validamos primero que la pista exista para evitar eliminar nombres inexistentes
        findCourtByName(name);
        courtRepository.eliminar(name);
    }

    @Override
    public Court findCourtByName(String name) {
        // Si no existe la pista, devolvemos 404 via CourtNotFoundException
        return courtRepository.buscarPorNombre(name)
                .orElseThrow(() -> new CourtNotFoundException("Pista no encontrada con nombre: " + name));
    }
    
}
