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
    public void deleteCourt(String id) {
        // Validamos primero que la pista exista para evitar eliminar ids inexistentes
        findCourtById(id);
        courtRepository.eliminar(id);
    }

    @Override
    public Court findCourtById(String id) {
        // Si no existe la pista, devolvemos 404 via CourtNotFoundException
        return courtRepository.findById(id)
                .orElseThrow(() -> new CourtNotFoundException("Pista no encontrada con id: " + id));
    }
}
