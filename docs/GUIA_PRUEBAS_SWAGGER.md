# Guía de Pruebas Swagger - TenisClub

## Objetivo

Esta guía te permite probar la aplicación paso a paso desde Swagger UI con ejemplos que puedes copiar y pegar directamente.

## Antes de empezar

1. Arranca la aplicación con `./mvnw spring-boot:run`.
2. Abre Swagger UI en `http://localhost:8080/swagger-ui/index.html`.
3. Si no carga, prueba también `http://localhost:8080/swagger-ui.html`.
4. Haz login y copia el token JWT para usar `Authorize`.

## Autenticación

### 1. Registrar un usuario

Endpoint: `POST /api/user/api/v1/auth/register`

Body:

```json
{
  "name": "Admin",
  "surname": "Sistema",
  "email": "admin@tenis.com",
  "password": "AdminPass123%",
  "phone": "+34600000000"
}
```

### 2. Hacer login

Endpoint: `POST /api/user/auth/login`

Body:

```json
{
  "email": "admin@tenis.com",
  "password": "AdminPass123%"
}
```

Respuesta esperada: copia el token devuelto en `token`.

### 3. Autorizar Swagger

En el botón `Authorize`, pega:

```text
Bearer TU_TOKEN_AQUI
```

## Mapa rápido de la API actual

### Usuarios

- `POST /api/user/api/v1/auth/register`
- `POST /api/user/auth/login`
- `DELETE /api/user/socios/{id}`
- `PUT /api/user/socios/{email}`

### Pistas

- `POST /api/pistas/pistas`
- `GET /api/pistas/disponibilidad?date=2026-06-25`
- `PUT /api/pistas/{name}`
- `DELETE /api/pistas/{name}`

### Reservas

- `POST /api/auth/booking`
- `GET /api/auth/getBooking`
- `DELETE /api/auth/cancelBooking/{id}`

### Torneos

- `POST /api/tournaments`
- `PUT /api/tournaments/{id}`
- `PATCH /api/tournaments/{id}/matches/{mId}`
- `POST /api/tournaments/{id}/registration/close`
- `POST /api/tournaments/{id}/start`
- `POST /api/tournaments/{id}/bracket/generate`
- `GET /api/tournaments/{id}/bracket`
- `POST /api/tournaments/{id}/join`
- `DELETE /api/tournaments/{id}/leave`
- `GET /api/tournaments/my-history`
- `DELETE /api/tournaments/{id}`

## Pruebas de Usuarios

### U1. Registro de usuario

Endpoint: `POST /api/user/api/v1/auth/register`

Body:

```json
{
  "name": "Maria",
  "surname": "Lopez",
  "email": "maria@tenis.com",
  "password": "MariaPass123%",
  "phone": "+34611111111"
}
```

Esperado: `201 Created`.

### U2. Login de usuario

Endpoint: `POST /api/user/auth/login`

Body:

```json
{
  "email": "maria@tenis.com",
  "password": "MariaPass123%"
}
```

Esperado: `200 OK` y token JWT.

### U3. Actualizar usuario

Endpoint: `PUT /api/user/socios/maria@tenis.com`

Body:

```json
{
  "name": "Maria",
  "surname": "Lopez Garcia",
  "password": "MariaPass123%",
  "phone": "+34622222222"
}
```

Esperado: `200 OK`.

### U4. Borrar usuario

Endpoint: `DELETE /api/user/socios/{id}`

Body:

```json
{
  "password": "MariaPass123%"
}
```

Esperado: `204 No Content`.

## Pruebas de Pistas

### P1. Crear pista

Endpoint: `POST /api/pistas/pistas`

Body:

```json
{
  "name": "Pista Central",
  "type": "HARD",
  "courtNumber": 1
}
```

Esperado: `201 Created`.

### P2. Consultar disponibilidad

Endpoint: `GET /api/pistas/disponibilidad?date=2026-06-25`

Esperado: `200 OK` con el calendario por pista.

### P3. Actualizar pista

Endpoint: `PUT /api/pistas/Pista%20Central`

Body:

```json
{
  "name": "Pista Central Renovada",
  "type": "HARD",
  "courtNumber": "2"
}
```

### P4. Eliminar pista

Endpoint: `DELETE /api/pistas/Pista%20Central%20Renovada`

Esperado: `204 No Content`.

## Pruebas de Reservas

### R1. Crear reserva

Endpoint: `POST /api/auth/booking`

Body:

```json
{
  "courtName": "Pista Central",
  "date": "2026-06-25",
  "startTime": "14:00",
  "endTime": "15:00"
}
```

Esperado: `201 Created`.

### R2. Ver mis reservas

Endpoint: `GET /api/auth/getBooking`

Esperado: `200 OK`.

### R3. Cancelar reserva

Endpoint: `DELETE /api/auth/cancelBooking/{id}`

Esperado: `204 No Content`.

## Pruebas de Torneos

Esta es la parte más importante de la guía. Aquí puedes validar el ciclo completo del torneo.

### Reglas que debe respetar el alta

- `name`, `type`, `location`, `startDate`, `endDate`, `registrationDeadline`, `minParticipants` y `maxParticipants` son obligatorios.
- `location` no puede estar vacío.
- `startDate` debe ser al menos 48 horas posterior a la fecha actual.
- `registrationDeadline` debe ser anterior o igual a `startDate`.
- `endDate` es obligatorio y debe ser posterior o igual a `startDate`.
- `minParticipants` debe ser como mínimo `2`.
- `minParticipants` no puede ser mayor que `maxParticipants`.
- Si el tipo es `ELIMINATORY`, `maxParticipants` debe ser potencia de 2.
- Si `autoStartWhenMinReached` es `true`, `minParticipants` también debe ser potencia de 2.
- El estado inicial lo fija la aplicación como `OPEN_REGISTRATION`.

### T1. Crear torneo válido

Endpoint: `POST /api/tournaments`

Body listo para copiar:

```json
{
  "name": "Torneo QA Mayo",
  "location": "Pista Central Club",
  "startDate": "2026-06-25T10:00:00",
  "endDate": "2026-06-30T18:00:00",
  "registrationDeadline": "2026-06-20T23:59:00",
  "maxParticipants": 16,
  "minParticipants": 8,
  "autoStartWhenMinReached": true,
  "type": "ELIMINATORIA",
  "prizes": [
    "Trofeo 1er puesto",
    "Medalla 2do puesto",
    "Diploma 3er puesto"
  ]
}
```

Notas:

- También puedes usar `ELIMINATORY` en `type`.
- No envíes `status`: la aplicación lo asigna sola.

Esperado:

- `201 Created`
- `status = OPEN_REGISTRATION`
- Guarda el `id` para el resto de pruebas.

### T2. Crear torneo con alias en castellano

Endpoint: `POST /api/tournaments`

Body:

```json
{
  "name": "Torneo Liga Verano",
  "location": "Pista Lateral",
  "startDate": "2026-07-10T09:00:00",
  "endDate": "2026-07-15T18:00:00",
  "registrationDeadline": "2026-07-05T23:59:00",
  "maxParticipants": 8,
  "minParticipants": 4,
  "autoStartWhenMinReached": false,
  "type": "ELIMINATORIA",
  "prizes": ["Trofeo"]
}
```

### T3. Validación de fecha de inicio demasiado próxima

Endpoint: `POST /api/tournaments`

Body:

```json
{
  "name": "Torneo Inválido",
  "location": "Club",
  "startDate": "2026-05-18T15:00:00",
  "endDate": "2026-05-18T16:00:00",
  "registrationDeadline": "2026-05-18T14:00:00",
  "maxParticipants": 2,
  "minParticipants": 2,
  "autoStartWhenMinReached": false,
  "type": "ELIMINATORIA",
  "prizes": []
}
```

Esperado: `400 Bad Request`.

### T4. Validación de `registrationDeadline`

Body:

```json
{
  "name": "Torneo Inválido",
  "location": "Club",
  "startDate": "2026-06-20T10:00:00",
  "endDate": "2026-06-25T18:00:00",
  "registrationDeadline": "2026-06-25T23:59:00",
  "maxParticipants": 16,
  "minParticipants": 8,
  "autoStartWhenMinReached": true,
  "type": "ELIMINATORIA",
  "prizes": []
}
```

Esperado: `400 Bad Request`.

### T5. `minParticipants` mayor que `maxParticipants`

Body:

```json
{
  "name": "Torneo Inválido",
  "location": "Club",
  "startDate": "2026-06-25T10:00:00",
  "endDate": "2026-06-30T18:00:00",
  "registrationDeadline": "2026-06-20T23:59:00",
  "maxParticipants": 8,
  "minParticipants": 16,
  "autoStartWhenMinReached": true,
  "type": "ELIMINATORIA",
  "prizes": []
}
```

Esperado: `400 Bad Request`.

### T6. `minParticipants` menor que 2

Body:

```json
{
  "name": "Torneo Inválido",
  "location": "Club",
  "startDate": "2026-06-25T10:00:00",
  "endDate": "2026-06-30T18:00:00",
  "registrationDeadline": "2026-06-20T23:59:00",
  "maxParticipants": 8,
  "minParticipants": 1,
  "autoStartWhenMinReached": false,
  "type": "ELIMINATORIA",
  "prizes": []
}
```

Esperado: `400 Bad Request`.

### T7. Actualizar torneo

Endpoint: `PUT /api/tournaments/{id}`

Body parcial:

```json
{
  "location": "Pista Principal",
  "maxParticipants": 16,
  "minParticipants": 8,
  "autoStartWhenMinReached": true
}
```

Notas:

- Solo actualiza los campos que envíes.
- No envíes `status`.

### T8. Cerrar inscripción

Endpoint: `POST /api/tournaments/{id}/registration/close`

Sin body.

Esperado:

- `200 OK`
- `status = REGISTRATION_CLOSED`

### T9. Iniciar torneo

Endpoint: `POST /api/tournaments/{id}/start`

Sin body.

Esperado:

- `200 OK`
- `status = IN_PROGRESS`

### T10. Generar bracket

Endpoint: `POST /api/tournaments/{id}/bracket/generate`

Sin body.

Esperado:

- `200 OK` si ya hay suficientes participantes.
- `400 Bad Request` si faltan participantes.

### T11. Ver bracket del torneo

Endpoint: `GET /api/tournaments/{id}/bracket`

Esperado: `200 OK` con el cuadro completo del torneo.

### T12. Registrar marcador de un partido

Endpoint: `PATCH /api/tournaments/{id}/matches/{mId}`

Body:

```json
{
  "scorePlayer1": 6,
  "scorePlayer2": 3
}
```

Esperado: `200 OK`.

### T13. Unirse al torneo

Endpoint: `POST /api/tournaments/{id}/join`

Sin body.

Esperado:

- `200 OK`
- El usuario autenticado queda añadido como participante.

### T14. Abandonar el torneo

Endpoint: `DELETE /api/tournaments/{id}/leave`

Sin body.

Esperado:

- `200 OK`
- El usuario autenticado queda eliminado del torneo.

### T15. Ver historial de torneos

Endpoint: `GET /api/tournaments/my-history`

Esperado: `200 OK` con la lista de torneos del usuario autenticado.

### T16. Eliminar torneo

Endpoint: `DELETE /api/tournaments/{id}`

Sin body.

Esperado: `204 No Content`.

## Orden recomendado de pruebas de Torneo

1. Crear un torneo válido.
2. Cerrar inscripción.
3. Intentar volver a cerrar inscripción para comprobar el `409`.
4. Unirse al torneo con un usuario socio.
5. Ver historial del usuario.
6. Generar bracket.
7. Ver bracket.
8. Registrar marcador.
9. Iniciar el torneo.
10. Eliminarlo al final si quieres limpiar datos.

## Problemas típicos

- Si Swagger devuelve `401`, revisa que hayas usado `Authorize` con `Bearer ` delante del token.
- Si no arranca la app, comprueba que no haya otra instancia usando el puerto `8080`.
- Si Mongo rechaza el documento de torneo, revisa que el body incluya `location`, `endDate`, `minParticipants` y `maxParticipants`.
