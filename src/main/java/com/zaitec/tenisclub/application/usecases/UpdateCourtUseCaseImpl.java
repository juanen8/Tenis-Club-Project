package com.zaitec.tenisclub.application.usecases;

import org.springframework.stereotype.Service;

import com.zaitec.tenisclub.dominio.exception.CourtNotFoundException;
import com.zaitec.tenisclub.dominio.model.Court;
import com.zaitec.tenisclub.dominio.ports.in.UpdateCourtUseCase;
import com.zaitec.tenisclub.dominio.ports.out.CourtRepository;

@Service
public class UpdateCourtUseCaseImpl implements UpdateCourtUseCase {

    private final CourtRepository courtRepository;// Repositorio de pistas para consultar y persistir cambios

    public UpdateCourtUseCaseImpl(CourtRepository courtRepository) {
        this.courtRepository = courtRepository;
    }

    @Override
    public Court updateCourt(String id, Court court) {
        // 1. Validamos que la pista exista
        Court existingCourt = findCourtById(id);
        // 2. Actualizamos los campos editables
        existingCourt.setName(court.getName());
        existingCourt.setType(court.getType());
        existingCourt.setCourtNumber(court.getCourtNumber());
        // 3. Guardamos y devolvemos la pista actualizada
        return courtRepository.guardar(existingCourt);
    }

    @Override
    public Court findCourtById(String id) {
        // Si no existe la pista, devolvemos 404 via CourtNotFoundException
        return courtRepository.findById(id)
                .orElseThrow(() -> new CourtNotFoundException("Pista no encontrada con id: " + id));
    }
}
