package com.zaitec.tenisclub.dominio.model;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;


// Modelo de dominio que representa una pista del club.
@Data
@NoArgsConstructor
@AllArgsConstructor
public class Court {
    private String id;
    private String name;
    private String type;
    private int courtNumber;

    // Método no usado; se mantiene para compatibilidad con código existente.
    public Object map(Object object) {
       
        throw new UnsupportedOperationException("Unimplemented method 'map'");
    }
}
