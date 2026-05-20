# Bateria de pruebas Swagger paso a paso

## 1) Objetivo

Esta bateria cubre, de extremo a extremo, las funcionalidades de la API:

1. Autenticacion
2. Usuarios
3. Pistas y disponibilidad
4. Reservas
5. Torneos

Incluye pruebas positivas, negativas y ejemplos para automatizar en Postman/Newman.

## 2) Preparacion del entorno

1. Arranca la app:

```bash
./mvnw spring-boot:run
```

2. Abre Swagger UI:

```text
http://localhost:8080/swagger-ui/index.html
```

3. Verifica que responde el contrato:

```text
http://localhost:8080/v3/api-docs
```

4. Crea dos usuarios de prueba:

- Admin: admin@tenis.com
- Socio: socio@tenis.com

5. Obtiene token JWT de ambos con login y guardalos como variables:

- `ADMIN_TOKEN`
- `SOCIO_TOKEN`

6. En Swagger, usa `Authorize` con formato:

```text
Bearer <TOKEN>
```

## 3) Datos base sugeridos

Usa estos datos para mantener trazabilidad entre pruebas:

- `COURT_NAME = Pista QA Central`
- `COURT_NAME_2 = Pista QA Central Renovada`
- `BOOKING_DATE = 2026-06-25`
- `TOURNAMENT_NAME = Torneo QA Mayo`

### 3.1 Regla de homogeneidad para BODY

Para que todas las pruebas se ejecuten igual y sean comparables:

1. Todas las pruebas incluyen un bloque `BODY`.
2. Si el endpoint no acepta request body (GET o algunos DELETE/POST), usa este bloque estandar:

```json
{}
```

3. En Swagger, cuando no exista caja de body para ese endpoint, ignora el pegado y ejecuta con path/query/header.
4. En Postman/Newman, puedes conservar `BODY {}` para mantener formato uniforme de coleccion.

### 3.2 Validaciones de BD aplicadas en esta bateria

1. `phone` usa formato internacional: `^\\+?[0-9]{9,15}$`.
2. `role` esperado en respuestas/BD: `admin` o `socio`.
3. Tipo de pista permitido: `tierra`, `césped`, `dura`.
4. `court_number`/`courtNumber` debe enviarse como entero.
5. `type` de torneo se prueba con enums validos de BD (ejemplo: `ELIMINATORY`).
6. `status` de torneo no se envia en create/update; lo gestiona backend.

## 4) Bateria por funcionalidad

## 4.1 Autenticacion

### A1. Registro de usuario (positivo)

1. Endpoint: `POST /api/user/api/v1/auth/register`
2. Body:

```json
{
  "name": "Socio",
  "surname": "QA",
  "email": "socio@tenis.com",
  "password": "SocioPass123%",
  "phone": "+34611111111"
}
```

3. Esperado:

- HTTP `201`
- Respuesta con `id`, `email`, `role` (`admin` o `socio`)

### A2. Registro duplicado (negativo)

1. Repite el mismo body de A1.
2. BODY:

```json
{
  "name": "Socio",
  "surname": "QA",
  "email": "socio@tenis.com",
  "password": "SocioPass123%",
  "phone": "+34611111111"
}
```

2. Esperado:

- HTTP `409`
- Mensaje de conflicto por email existente

### A3. Login correcto (positivo)

1. Endpoint: `POST /api/user/auth/login`
2. Body:

```json
{
  "email": "socio@tenis.com",
  "password": "SocioPass123%"
}
```

3. Esperado:

- HTTP `200`
- Campo `token` no vacio

### A4. Login con password incorrecta (negativo)

1. Cambia `password` por un valor invalido.
2. BODY:

```json
{
  "email": "socio@tenis.com",
  "password": "ClaveIncorrecta123%"
}
```

2. Esperado:

- HTTP `401`

## 4.2 Usuarios

### U1. Actualizar propio usuario (positivo)

1. Autoriza con token del socio.
2. Endpoint: `PUT /api/user/socios/{email}` con `email = socio@tenis.com`
3. Body:

```json
{
  "surname": "QA Actualizado",
  "phone": "+34622222222"
}
```

4. Esperado:

- HTTP `200`
- Refleja cambios

### U2. Actualizar otro usuario sin ser admin (negativo)

1. Con token socio, intenta editar otro email.
2. BODY:

```json
{
  "surname": "Intento No Permitido",
  "phone": "+34633333333"
}
```

2. Esperado:

- HTTP `403`

### U3. Eliminar cuenta con password correcta (positivo)

1. Endpoint: `DELETE /api/user/socios/{id}`
2. Body:

```json
{
  "password": "SocioPass123%"
}
```

3. Esperado:

- HTTP `204`

### U4. Eliminar cuenta con password incorrecta (negativo)

1. Mismo endpoint con password invalida.
2. BODY:

```json
{
  "password": "PasswordIncorrecta123%"
}
```

2. Esperado:

- HTTP `400` o `403` (segun validacion de negocio)

## 4.3 Pistas y disponibilidad

### P1. Crear pista como admin (positivo)

1. Autoriza con token admin.
2. Endpoint: `POST /api/pistas/pistas`
3. Body:

```json
{
  "name": "Pista QA Central",
  "type": "dura",
  "courtNumber": 1
}
```

4. Esperado:

- HTTP `201`

### P2. Crear pista como socio (negativo)

1. Repite P1 con token socio.
2. BODY:

```json
{
  "name": "Pista QA Central",
  "type": "dura",
  "courtNumber": 1
}
```

2. Esperado:

- HTTP `403`

### P3. Consultar disponibilidad por fecha (positivo)

1. Endpoint: `GET /api/pistas/disponibilidad?date=2026-06-25`
2. BODY (homogeneo):

```json
{}
```

2. Esperado:

- HTTP `200`
- Estructura tipo mapa de pista -> franjas

### P4. Consultar disponibilidad con fecha invalida (negativo)

1. Usa `date=25-06-2026`.
2. BODY (homogeneo):

```json
{}
```

2. Esperado:

- HTTP `400`

### P5. Actualizar pista (positivo)

1. Endpoint: `PUT /api/pistas/{name}` con `name = Pista QA Central`
2. Body:

```json
{
  "name": "Pista QA Central Renovada",
  "type": "tierra",
  "courtNumber": 2
}
```

3. Esperado:

- HTTP `200`

### P6. Eliminar pista (positivo)

1. Endpoint: `DELETE /api/pistas/{name}` con `name = Pista QA Central Renovada`
2. BODY (homogeneo):

```json
{}
```

2. Esperado:

- HTTP `204`

## 4.4 Reservas

### R1. Crear reserva valida (positivo)

1. Autoriza con token socio.
2. Endpoint: `POST /api/auth/booking`
3. Body:

```json
{
  "courtName": "Pista QA Central",
  "date": "2026-06-25",
  "startTime": "14:00",
  "endTime": "15:00"
}
```

4. Esperado:

- HTTP `201`
- Guardar `bookingId`

### R2. Crear reserva en franja ocupada (negativo)

1. Repite R1 con mismos datos.
2. BODY:

```json
{
  "courtName": "Pista QA Central",
  "date": "2026-06-25",
  "startTime": "14:00",
  "endTime": "15:00"
}
```

2. Esperado:

- HTTP `409`

### R3. Listar mis reservas (positivo)

1. Endpoint: `GET /api/auth/getBooking`
2. BODY (homogeneo):

```json
{}
```

2. Esperado:

- HTTP `200`
- Array con la reserva creada

### R4. Cancelar reserva propia (positivo)

1. Endpoint: `DELETE /api/auth/cancelBooking/{id}`
2. BODY (homogeneo):

```json
{}
```

2. Esperado:

- HTTP `204`

### R5. Cancelar reserva inexistente (negativo)

1. Usa un id inexistente.
2. BODY (homogeneo):

```json
{}
```

2. Esperado:

- HTTP `404`

## 4.5 Torneos

### T1. Crear torneo valido (positivo)

1. Autoriza con token admin.
2. Endpoint: `POST /api/tournaments`
3. Body:

```json
{
  "name": "Torneo QA Mayo",
  "location": "Club QA",
  "startDate": "2026-06-25T10:00:00",
  "endDate": "2026-06-30T18:00:00",
  "registrationDeadline": "2026-06-20T23:59:00",
  "maxParticipants": 16,
  "minParticipants": 8,
  "autoStartWhenMinReached": true,
  "type": "ELIMINATORY",
  "prizes": ["Trofeo", "Medalla"]
}
```

4. Esperado:

- HTTP `201`
- `status = OPEN_REGISTRATION`
- Guardar `tournamentId`

### T2. Crear torneo con validacion de fechas incorrecta (negativo)

1. Pon `registrationDeadline` posterior a `startDate`.
2. BODY:

```json
{
  "name": "Torneo QA Fechas Invalidas",
  "location": "Club QA",
  "startDate": "2026-06-25T10:00:00",
  "endDate": "2026-06-30T18:00:00",
  "registrationDeadline": "2026-06-26T23:59:00",
  "maxParticipants": 16,
  "minParticipants": 8,
  "autoStartWhenMinReached": true,
  "type": "ELIMINATORY",
  "prizes": ["Trofeo", "Medalla"]
}
```

2. Esperado:

- HTTP `400`

### T3. Unirse al torneo como socio (positivo)

1. Autoriza con token socio.
2. Endpoint: `POST /api/tournaments/{id}/join`
3. BODY (homogeneo):

```json
{}
```

3. Esperado:

- HTTP `200`

### T4. Unirse dos veces (negativo)

1. Repite T3 con mismo usuario.
2. BODY (homogeneo):

```json
{}
```

2. Esperado:

- HTTP `409`

### T5. Cerrar inscripcion como admin (positivo)

1. Autoriza con token admin.
2. Endpoint: `POST /api/tournaments/{id}/registration/close`
3. BODY (homogeneo):

```json
{}
```

3. Esperado:

- HTTP `200`
- `status = REGISTRATION_CLOSED`

### T6. Generar bracket (positivo)

1. Endpoint: `POST /api/tournaments/{id}/bracket/generate`
2. BODY (homogeneo):

```json
{}
```

2. Esperado:

- HTTP `200`
- Lista de `matches` generada

### T7. Consultar bracket (positivo)

1. Endpoint: `GET /api/tournaments/{id}/bracket`
2. BODY (homogeneo):

```json
{}
```

2. Esperado:

- HTTP `200`
- Array de partidos

### T8. Consultar clasificacion (positivo)

1. Endpoint: `GET /api/tournaments/{id}/standings`
2. BODY (homogeneo):

```json
{}
```

2. Esperado:

- HTTP `200`
- Array con `position`, `wins`, `losses`, `points`

### T9. Actualizar marcador de partido (positivo)

1. Endpoint: `PATCH /api/tournaments/{id}/matches/{mId}`
2. Body:

```json
{
  "scorePlayer1": 6,
  "scorePlayer2": 4
}
```

3. Esperado:

- HTTP `200`

### T10. Iniciar torneo (positivo)

1. Endpoint: `POST /api/tournaments/{id}/start`
2. BODY (homogeneo):

```json
{}
```

2. Esperado:

- HTTP `200`
- `status = IN_PROGRESS`

### T11. Historial del socio (positivo)

1. Autoriza con token socio.
2. Endpoint: `GET /api/tournaments/my-history`
3. BODY (homogeneo):

```json
{}
```

3. Esperado:

- HTTP `200`

### T12. Torneos activos (positivo)

1. Endpoint: `GET /api/tournaments/active`
2. BODY (homogeneo):

```json
{}
```

2. Esperado:

- HTTP `200`

### T13. Abandonar torneo (regla de estado) (negativo/positivo)

1. Endpoint: `DELETE /api/tournaments/{id}/leave`
2. BODY (homogeneo):

```json
{}
```

2. Esperado:

- HTTP `204` si el estado lo permite
- HTTP `403` si ya esta en progreso y la regla de negocio lo impide

### T14. Eliminar torneo (limpieza)

1. Autoriza con token admin.
2. Endpoint: `DELETE /api/tournaments/{id}`
3. BODY (homogeneo):

```json
{}
```

3. Esperado:

- HTTP `204`

## 5) Secuencia recomendada de ejecucion (E2E)

1. Registrar admin/socio y hacer login.
2. Crear pista.
3. Consultar disponibilidad.
4. Crear reserva y verificar conflicto de doble reserva.
5. Crear torneo.
6. Unir socio.
7. Cerrar inscripcion.
8. Generar bracket.
9. Consultar bracket y standings.
10. Registrar marcador.
11. Iniciar torneo.
12. Consultar historial y torneos activos.
13. Limpiar datos de prueba.

## 6) Criterios de aceptacion minimos

1. Todas las pruebas positivas devuelven el estado esperado.
2. Todas las pruebas negativas devuelven error controlado (`400`, `401`, `403`, `404`, `409`).
3. No hay `500` en ningun caso del flujo normal.
4. El JWT se exige donde corresponde.
5. Las restricciones por rol (ADMIN/SOCIO) se cumplen.

## 7) Ejemplos para automatizar pruebas

## 7.1 Estructura recomendada en Postman

1. Coleccion: `TenisClub API`.
2. Variables de coleccion:

- `baseUrl = http://localhost:8080`
- `adminEmail`
- `adminPassword`
- `socioEmail`
- `socioPassword`
- `adminToken`
- `socioToken`
- `courtName`
- `bookingId`
- `tournamentId`
- `matchId`

3. Carpetas:

- `01-Auth`
- `02-Usuarios`
- `03-Pistas`
- `04-Reservas`
- `05-Torneos`

## 7.2 Script de test Postman (ejemplo login)

Pestana `Tests` para `POST /api/user/auth/login`:

```javascript
pm.test("Status 200", function () {
  pm.response.to.have.status(200);
});

const body = pm.response.json();
pm.test("Token presente", function () {
  pm.expect(body.token).to.be.a("string").and.not.empty;
});

pm.collectionVariables.set("socioToken", body.token);
```

## 7.3 Script para guardar ids dinamicos

Pestana `Tests` para crear reserva:

```javascript
pm.test("Status 201", function () {
  pm.response.to.have.status(201);
});

const body = pm.response.json();
pm.collectionVariables.set("bookingId", body.id);
```

Pestana `Tests` para crear torneo:

```javascript
pm.test("Status 201", function () {
  pm.response.to.have.status(201);
});

const body = pm.response.json();
pm.collectionVariables.set("tournamentId", body.id);
```

## 7.4 Authorization automatica por carpeta (Bearer)

En cada request protegida usa header:

```text
Authorization: Bearer {{socioToken}}
```

Para endpoints admin:

```text
Authorization: Bearer {{adminToken}}
```

## 7.5 Ejemplo de asercion de errores (caso negativo)

Para prueba de conflicto en join duplicado:

```javascript
pm.test("Status 409", function () {
  pm.response.to.have.status(409);
});

const body = pm.response.json();
pm.test("Error con mensaje", function () {
  pm.expect(body).to.have.property("message");
});
```

## 7.6 Ejecucion automatica con Newman

1. Exporta coleccion y environment de Postman.
2. Ejecuta:

```bash
newman run TenisClub.postman_collection.json -e local.postman_environment.json --reporters cli,junit --reporter-junit-export newman-report.xml
```

3. Criterio de CI:

- Pipeline falla si alguna prueba falla.
- Publicar `newman-report.xml` como artefacto.

## 7.7 Smoke automatizado minimo (10 pruebas)

1. Login admin.
2. Login socio.
3. Crear pista (admin).
4. Ver disponibilidad.
5. Crear reserva (socio).
6. Crear torneo (admin).
7. Unirse al torneo (socio).
8. Cerrar inscripcion (admin).
9. Generar bracket (admin).
10. Obtener bracket (admin).

## 8) Matriz rapida de cobertura

1. Seguridad: sin token -> `401` en endpoints protegidos.
2. Roles: socio en endpoint admin -> `403`.
3. Validacion de entrada: datos invalidos -> `400`.
4. Integridad de negocio: conflictos -> `409`.
5. Recursos inexistentes: ids invalidos -> `404`.

## 9) Checklist final de salida

1. Sin errores `500` en la bateria completa.
2. Todos los ids dinamicos se guardan y reutilizan correctamente.
3. Las pruebas de limpieza eliminan datos de QA.
4. El reporte de Newman queda adjunto en CI.
