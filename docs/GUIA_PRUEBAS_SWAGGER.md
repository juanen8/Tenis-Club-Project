# Guía de Pruebas Swagger - Administración de Torneos

## Preparación Inicial

### Paso 0: Arranque y Autenticación

```
1. Abre terminal en carpeta del backend.
2. Ejecuta: ./mvnw spring-boot:run
3. Espera a que aparezca "Started TenisclubApplication in X seconds".
4. Abre navegador: http://localhost:8080/swagger-ui/html
5. Verifica que la UI de Swagger cargue correctamente.
```

### Paso 1: Login como ADMIN

```
En Swagger, busca POST /api/user/auth/login

Body:
{
  "email": "admin@tenis.com",
  "password": "AdminPass123%"
}

Si no existe, primero haz:
POST /api/user/api/v1/auth/register

Body:
{
  "name": "Admin",
  "surname": "Sistemas",
  "email": "admin@tenis.com",
  "password": "AdminPass123%",
  "phone": "+34600000000"
}

Luego haz login. Copia el token devuelto.

En Swagger, pulsa botón "Authorize" arriba a la derecha.
Pega en el campo: Bearer <tu_token_aqui>
Pulsa Authorize.
```

---

## Batería de Pruebas

### SECCIÓN A: CREAR TORNEO (CASOS VÁLIDOS)

#### Prueba A1: Crear Torneo Eliminatorio Válido

**Endpoint**: POST /api/tournaments

**Rol**: ADMIN (verificado via Authorize)

**Body**:
```json
{
  "name": "Torneo QA Mayo Semana 1",
  "location": "Pista Central Club",
  "startDate": "2026-06-25T10:00:00",
  "endDate": "2026-06-30T18:00:00",
  "registrationDeadline": "2026-06-20T23:59:00",
  "minParticipants": 8,
  "maxParticipants": 16,
  "autoStartWhenMinReached": true,
  "type": "ELIMINATORIA",
  "prizes": ["Trofeo 1er Lugar", "Medalla 2do Lugar", "Diploma 3er Lugar"]
}
```

**Esperado**: 
- Status: **201 Created**
- Body incluye:
  - `id`: guardar este valor (será `{tournamentId}` en siguientes pruebas)
  - `status`: "OPEN_REGISTRATION"
  - `registrationDeadline`: "2026-06-20T23:59:00"
  - `minParticipants`: 8
  - `maxParticipants`: 16
  - `autoStartWhenMinReached`: true

**Validación**: ✅ / ❌

---

#### Prueba A2: Crear Torneo sin AutoStart

**Endpoint**: POST /api/tournaments

**Body**:
```json
{
  "name": "Torneo QA Mayo Semana 2",
  "location": "Pista Lateral",
  "startDate": "2026-07-01T14:00:00",
  "endDate": "2026-07-05T19:00:00",
  "registrationDeadline": "2026-06-25T23:59:00",
  "minParticipants": 4,
  "maxParticipants": 8,
  "autoStartWhenMinReached": false,
  "type": "ELIMINATORIA",
  "prizes": ["Trofeo"]
}
```

**Esperado**: 
- Status: **201 Created**
- `autoStartWhenMinReached`: false
- Permite que admin inicie manualmente sin autoarranque.

**Validación**: ✅ / ❌

---

### SECCIÓN B: VALIDACIONES DE CREACIÓN (ERRORES ESPERADOS 400)

#### Prueba B1: StartDate Antes de 48 Horas

**Endpoint**: POST /api/tournaments

**Body** (modifica solo startDate):
```json
{
  "name": "Torneo Inválido",
  "location": "Club",
  "startDate": "2026-05-18T15:00:00",
  "endDate": "2026-05-18T16:00:00",
  "registrationDeadline": "2026-05-18T14:00:00",
  "minParticipants": 2,
  "maxParticipants": 2,
  "autoStartWhenMinReached": false,
  "type": "LIGUILLA",
  "prizes": []
}
```

**Esperado**: 
- Status: **400 Bad Request**
- Mensaje: "La fecha de inicio debe ser al menos 48 horas posterior a la fecha actual."

**Validación**: ✅ / ❌

---

#### Prueba B2: RegistrationDeadline Posterior a StartDate

**Endpoint**: POST /api/tournaments

**Body**:
```json
{
  "name": "Torneo Inválido",
  "location": "Club",
  "startDate": "2026-06-20T10:00:00",
  "endDate": "2026-06-25T18:00:00",
  "registrationDeadline": "2026-06-25T23:59:00",
  "minParticipants": 8,
  "maxParticipants": 16,
  "autoStartWhenMinReached": true,
  "type": "ELIMINATORIA",
  "prizes": []
}
```

**Esperado**: 
- Status: **400 Bad Request**
- Mensaje: "La fecha limite de inscripcion debe ser igual o anterior al inicio del torneo."

**Validación**: ✅ / ❌

---

#### Prueba B3: MinParticipants > MaxParticipants

**Endpoint**: POST /api/tournaments

**Body**:
```json
{
  "name": "Torneo Inválido",
  "location": "Club",
  "startDate": "2026-06-25T10:00:00",
  "endDate": "2026-06-30T18:00:00",
  "registrationDeadline": "2026-06-20T23:59:00",
  "minParticipants": 32,
  "maxParticipants": 16,
  "autoStartWhenMinReached": true,
  "type": "ELIMINATORIA",
  "prizes": []
}
```

**Esperado**: 
- Status: **400 Bad Request**
- Mensaje: "El minimo de participantes no puede ser mayor que el maximo."

**Validación**: ✅ / ❌

---

#### Prueba B4: MaxParticipants NO Potencia de 2 en ELIMINATORIA

**Endpoint**: POST /api/tournaments

**Body**:
```json
{
  "name": "Torneo Inválido",
  "location": "Club",
  "startDate": "2026-06-25T10:00:00",
  "endDate": "2026-06-30T18:00:00",
  "registrationDeadline": "2026-06-20T23:59:00",
  "minParticipants": 6,
  "maxParticipants": 15,
  "autoStartWhenMinReached": false,
  "type": "ELIMINATORIA",
  "prizes": []
}
```

**Esperado**: 
- Status: **400 Bad Request**
- Mensaje: "Para torneos ELIMINATORY el número de participantes debe ser potencia de 2 (8, 16, 32...)."

**Validación**: ✅ / ❌

---

#### Prueba B5: AutoStartWhenMinReached=true pero MinParticipants NO Potencia de 2

**Endpoint**: POST /api/tournaments

**Body**:
```json
{
  "name": "Torneo Inválido",
  "location": "Club",
  "startDate": "2026-06-25T10:00:00",
  "endDate": "2026-06-30T18:00:00",
  "registrationDeadline": "2026-06-20T23:59:00",
  "minParticipants": 7,
  "maxParticipants": 16,
  "autoStartWhenMinReached": true,
  "type": "ELIMINATORIA",
  "prizes": []
}
```

**Esperado**: 
- Status: **400 Bad Request**
- Mensaje: "Si activas autoarranque por minimo, el minimo de participantes debe ser potencia de 2."

**Validación**: ✅ / ❌

---

### SECCIÓN C: CERRAR INSCRIPCIÓN

Usar `{tournamentId}` del torneo creado en A1.

#### Prueba C1: Cerrar Inscripción en Estado Válido

**Endpoint**: POST /api/tournaments/{tournamentId}/registration/close

**Parámetro**: Reemplaza {tournamentId} con el ID guardado de A1.

**Body**: Vacío (sin body)

**Esperado**: 
- Status: **200 OK**
- Respuesta contiene:
  - `status`: "REGISTRATION_CLOSED"
  - Resto de campos del torneo intactos.

**Validación**: ✅ / ❌

---

#### Prueba C2: Cerrar Inscripción Sobre Estado Inválido

**Endpoint**: POST /api/tournaments/{tournamentId}/registration/close

**Nota**: Ejecuta sobre el **mismo tournamentId** de C1 (ya está cerrado).

**Esperado**: 
- Status: **409 Conflict**
- Mensaje: "Solo se puede cerrar la inscripcion cuando el torneo esta en OPEN_REGISTRATION."

**Validación**: ✅ / ❌

---

### SECCIÓN D: GENERAR EMPAREJAMIENTOS

Usar un torneo nuevo que NO haya iniciado aún. Si necesitas, crea otro con A2.

#### Prueba D1: Generar Bracket sin Participantes

**Endpoint**: POST /api/tournaments/{tournamentId}/bracket/generate

**Esperado**: 
- Status: **400 Bad Request**
- Mensaje: "Se necesitan al menos 2 participantes para generar emparejamientos."

**Validación**: ✅ / ❌

**Nota**: Cuando vuestros compañeros implementen inscripción, este endpoint devolverá 200 OK con el cuadro generado.

---

#### Prueba D2: Generar Bracket sobre Torneo Inexistente

**Endpoint**: POST /api/tournaments/ID_FALSO/bracket/generate

**Esperado**: 
- Status: **404 Not Found**
- Mensaje: "Torneo con id 'ID_FALSO' no encontrado."

**Validación**: ✅ / ❌

---

### SECCIÓN E: INICIAR TORNEO

#### Prueba E1: Iniciar Torneo sin Mínimo de Participantes

**Endpoint**: POST /api/tournaments/{tournamentId}/start

(Usar un torneo que tiene 0 participantes, por ejemplo el de A1 o A2)

**Esperado**: 
- Status: **400 Bad Request**
- Mensaje: "No se puede iniciar el torneo: no se alcanzo el minimo de participantes."

**Validación**: ✅ / ❌

**Nota**: Cuando implementen inscripción y al menos 8 usuarios se unan, este endpoint devolverá 200 OK y pasará torneo a IN_PROGRESS.

---

#### Prueba E2: Iniciar Torneo Inexistente

**Endpoint**: POST /api/tournaments/ID_FALSO/start

**Esperado**: 
- Status: **404 Not Found**
- Mensaje: "Torneo con id 'ID_FALSO' no encontrado."

**Validación**: ✅ / ❌

---

### SECCIÓN F: REGISTRAR MARCADOR

#### Prueba F1: Registrar Marcador en Torneo No IN_PROGRESS

**Endpoint**: PATCH /api/tournaments/{tournamentId}/matches/match_id_cualquiera

**Body**:
```json
{
  "scorePlayer1": 6,
  "scorePlayer2": 4
}
```

**Esperado**: 
- Status: **400 Bad Request**
- Mensaje: "Solo se puede registrar marcador en torneos en curso."

**Validación**: ✅ / ❌

---

#### Prueba F2: Registrar Marcador con Score Negativo

**Endpoint**: PATCH /api/tournaments/{tournamentId}/matches/match_cualquiera

**Body**:
```json
{
  "scorePlayer1": -1,
  "scorePlayer2": 4
}
```

**Esperado**: 
- Status: **400 Bad Request**
- Mensaje: "Los marcadores no pueden ser negativos."

**Validación**: ✅ / ❌

---

#### Prueba F3: Registrar Marcador con Empate

**Endpoint**: PATCH /api/tournaments/{tournamentId}/matches/match_cualquiera

**Body**:
```json
{
  "scorePlayer1": 6,
  "scorePlayer2": 6
}
```

**Esperado**: 
- Status: **400 Bad Request**
- Mensaje: "En eliminatoria no se permiten empates en el resultado final."

**Validación**: ✅ / ❌

---

#### Prueba F4: Registrar Marcador con Match Inexistente

**Endpoint**: PATCH /api/tournaments/{tournamentId}/matches/ID_FALSO

**Body**:
```json
{
  "scorePlayer1": 6,
  "scorePlayer2": 4
}
```

**Esperado**: 
- Status: **404 Not Found**
- Mensaje: "Partido con id 'ID_FALSO' no encontrado en el torneo."

**Validación**: ✅ / ❌

---

### SECCIÓN G: SEGURIDAD (AUTENTICACIÓN Y AUTORIZACIÓN)

#### Prueba G1: POST /api/tournaments sin Token

**Endpoint**: POST /api/tournaments

**Acción**: Pulsa el botón de "Logout" (Authorize) o abre una pestaña de incógnito sin token.

**Body**: Torneo válido de A1.

**Esperado**: 
- Status: **401 Unauthorized**

**Validación**: ✅ / ❌

---

#### Prueba G2: POST /api/tournaments/{id}/start con Rol SOCIO

**Endpoint**: POST /api/tournaments/{tournamentId}/start

**Acción**: 
- Haz login con un usuario SOCIO (no ADMIN).
- Autoriza en Swagger con ese token.

**Esperado**: 
- Status: **403 Forbidden**

**Validación**: ✅ / ❌

---

#### Prueba G3: POST /api/tournaments/{id}/registration/close con Rol SOCIO

**Endpoint**: POST /api/tournaments/{tournamentId}/registration/close

**Acción**: Usa token SOCIO.

**Esperado**: 
- Status: **403 Forbidden**

**Validación**: ✅ / ❌

---

#### Prueba G4: PATCH /api/tournaments/{id}/matches/{mId} con Rol SOCIO

**Endpoint**: PATCH /api/tournaments/{tournamentId}/matches/match_id/

**Acción**: Usa token SOCIO.

**Body**:
```json
{
  "scorePlayer1": 6,
  "scorePlayer2": 4
}
```

**Esperado**: 
- Status: **403 Forbidden**

**Validación**: ✅ / ❌

---

### SECCIÓN H: ACTUALIZAR TORNEO

#### Prueba H1: Actualizar Torneo en Estado OPEN_REGISTRATION

**Endpoint**: PUT /api/tournaments/{tournamentId}

**Body** (actualización parcial):
```json
{
  "name": "Torneo QA Mayo - Nombre Actualizado",
  "maxParticipants": 32,
  "minParticipants": 16
}
```

**Esperado**: 
- Status: **200 OK**
- Respuesta contiene:
  - `name`: "Torneo QA Mayo - Nombre Actualizado"
  - `maxParticipants`: 32
  - `minParticipants`: 16

**Validación**: ✅ / ❌

---

#### Prueba H2: Actualizar Torneo en Estado IN_PROGRESS (Error Esperado)

**Nota**: Esta prueba solo es posible si lograste que un torneo llegue a IN_PROGRESS.

**Endpoint**: PUT /api/tournaments/{tournamentId_IN_PROGRESS}

**Body**:
```json
{
  "name": "Cambio Prohibido"
}
```

**Esperado**: 
- Status: **400 Bad Request**
- Mensaje: "No se puede editar un torneo en curso, finalizado o cancelado."

**Validación**: ✅ / ❌

---

## Resumen de Ejecución

### Checklist General

- [ ] Preparación: Backend arrancado, Swagger accesible, autenticación como ADMIN.
- [ ] Sección A: Ambos casos de creación válida pasaron (201).
- [ ] Sección B: Todos los errores de validación correctos (400).
- [ ] Sección C: Cierre de inscripción funciona (primera 200, segunda 409).
- [ ] Sección D: Errores por falta de participantes y ID inválido (400 y 404).
- [ ] Sección E: Inicio de torneo rechaza mínimo insuficiente (400).
- [ ] Sección F: Marcador valida negativo, empate, torneo no activo (todos 400).
- [ ] Sección G: Seguridad bloquea sin token y rechaza rol SOCIO (401 y 403).
- [ ] Sección H: Update funciona en estado válido, rechaza en progreso.

### Estado Post-Test

**Esperado Actualmente**:
- 8 pruebas de creación/validación ✅
- 6 pruebas de cierre/inicio/bracket 🔶 (dependen de participantes)
- 4 pruebas de marcador 🔶 (torneo no IN_PROGRESS)
- 4 pruebas de seguridad ✅
- 2 pruebas de update ✅ / 🔶

**Estado Final (con inscripción implementada)**:
- Todas las 🔶 pasarán a ✅.
- Flujo end-to-end completo: crear → inscribir → iniciar → registrar → finalizar.

---

## Notas Importantes

1. **Token Expiración**: Si Swagger devuelve 401 en endpoints que antes funcionaban, haz login de nuevo.
2. **IDs Dinámicos**: Siempre guarda el `id` devuelto en respuestas 201 para usarlos en próximas pruebas.
3. **Dates Futuras**: Las pruebas usan fechas de junio/julio 2026 para evitar conflictos con la regla de 48h.
4. **Potencia de 2**: En ELIMINATORIA, solo valores válidos son 2, 4, 8, 16, 32, 64, 128...
5. **AutoStart**: Si es true, el mínimo DEBE ser potencia de 2. Si es false, no hay restricción de potencia para mínimo.

