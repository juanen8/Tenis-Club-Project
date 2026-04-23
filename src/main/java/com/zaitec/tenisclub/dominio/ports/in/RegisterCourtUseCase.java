package com.zaitec.tenisclub.dominio.ports.in;

import com.zaitec.tenisclub.dominio.model.Court;

public interface RegisterCourtUseCase {
    Court registerCourt(Court court);
}
