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
    public Court updateCourt(String name, Court court) {
        Court existingCourt = courtRepository.buscarPorNombre(name)
                .orElseThrow(() -> new CourtNotFoundException("Pista no encontrada con nombre: " + name));

        // Actualizar campos solo si no son null o blank
        if (court.getName() != null && !court.getName().isBlank()) {
            existingCourt.setName(court.getName());
        }
        if (court.getType() != null && !court.getType().isBlank()) {
            existingCourt.setType(court.getType());
        }
        if (court.getCourtNumber() > 0) {
            existingCourt.setCourtNumber(court.getCourtNumber());
        }

        // Devolvemos la pista actualizada después de guardarla en el repositorio.
        return courtRepository.guardar(existingCourt);
    }

    @Override
    public Court findCourtByName(String name) {
        // Si no existe la pista, devolvemos 404 via CourtNotFoundException
        return courtRepository.buscarPorNombre(name)
                .orElseThrow(() -> new CourtNotFoundException("Pista no encontrada con nombre: " + name));
    }
}
