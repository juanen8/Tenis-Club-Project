# Informe de Implementación - Administración de Torneos

## Resumen Ejecutivo

Se ha implementado el núcleo de administración y automatización de ciclo de vida de torneos en el backend. La implementación incluye la generación automática de emparejamientos (bracket), reglas de transición de estado, validaciones de negocio reforzadas y endpoints administrativos nuevos. El contrato OpenAPI ha sido actualizado íntegramente para reflejar los cambios.

Esta es una entrega **de funcionalidad administrativa**. Los endpoints de **participación de usuarios** (inscripción, abandono, historial, bracket público, standings) permanecen sin implementar según plan acordado y quedan asignados al equipo de desarrollo de frontales.

---

## 1. LO QUE HEMOS IMPLEMENTADO

### 1.1 Nuevos Campos de Modelo

Se extendió la entidad `Tournament` con campos que gobiernan el ciclo de vida:

- **`registrationDeadline`** (LocalDateTime): fecha y hora límite para inscripciones. Al superarse, el sistema valida mínimo y cancela o arranca automáticamente.
- **`minParticipants`** (Integer): umbral mínimo obligatorio. No se puede iniciar torneo sin alcanzarlo.
- **`autoStartWhenMinReached`** (Boolean): bandera de arranque automático. Si es `true`, el torneo inicia inmediatamente al cumplir el mínimo sin esperar al cierre de inscripción.

Estos campos fueron añadidos a:
- Modelo de dominio (`Tournament.java`)
- Documento MongoDB (`TournamentDocument.java`)
- DTOs de solicitud y respuesta (`TournamentRequestDTO`, `UpdateTournamentRequestDTO`, `TournamentResponseDTO`)

### 1.2 Casos de Uso Administrativos Nuevos

#### **1.2.1 Cierre de Inscripción** (`CloseTournamentRegistrationUseCase`)
- **Propósito**: Transicionar torneo de `OPEN_REGISTRATION` a `REGISTRATION_CLOSED` de forma manual.
- **Validaciones**: Solo aplica cuando status es `OPEN_REGISTRATION`. Si no, lanza excepción 409 (Conflict).
- **Efecto**: Bloquea nuevas altas de participantes. El sistema puede luego iniciar el torneo automáticamente si se cumple el mínimo.
- **Caso de uso**: Administrador cierra inscripciones antes de fecha límite si el torneo tiene participantes suficientes.

#### **1.2.2 Inicio de Torneo** (`StartTournamentUseCase`)
- **Propósito**: Pasar torneo a `IN_PROGRESS` e iniciar competición.
- **Validaciones**:
  - Torneo debe existir.
  - Estado debe ser `OPEN_REGISTRATION`, `REGISTRATION_CLOSED`, `WAITING_FOR_PLAYERS` o `SCHEDULED`.
  - Participantes actuales >= mínimo requerido (si no hay minParticipants explícito, usa maxParticipants).
- **Efecto automático**: Si el tipo de torneo soporta bracket (ELIMINATORY, SINGLE_ELIMINATION, KNOCKOUT), genera automáticamente los emparejamientos.
- **Resultado**: Torneo queda en `IN_PROGRESS` con partidos listos para registrar resultados.

#### **1.2.3 Generación de Emparejamientos** (`GenerateTournamentBracketUseCase`)
- **Propósito**: Crear manualmente el cuadro de eliminación antes de iniciar.
- **Validaciones**:
  - Participantes >= 2.
  - Número de participantes es potencia de 2 (2, 4, 8, 16, 32, etc.).
  - Estado no es `IN_PROGRESS`, `FINISHED` o `CANCELLED`.
- **Algoritmo**: Genera ronda inicial con jugadores aleatorizados, enlaza rondas sucesivas con `nextMatchId` para promoción automática de ganadores.
- **Caso de uso**: Administrador puede previsualizar o regenerar bracket antes de iniciar torneo.

### 1.3 Servicio de Lógica de Bracket

Se creó **`TournamentBracketService`** con responsabilidades:

- **Validar tipo de torneo**: Determina si soporta cuadro de eliminación directa.
- **Generar estructura**: Crea árbol de partidos con:
  - Ronda 1: jugadores apareados de forma aleatoria.
  - Rondas sucesivas: partidos vacíos (sin jugadores asignados aún), esperando resultados de ronda previa.
  - Encadenamiento: cada partido conoce su `nextMatchId` para ubicar al ganador automáticamente.
  - Marcado de final: el último partido se marca como `isFinal=true` para finalizar torneo al resolverse.

### 1.4 Automatización de Ciclo de Vida

Se implementó **`TournamentLifecycleScheduler`** con ejecución cada 60 segundos:

- **Autoarranque por mínimo**: Si torneo tiene `autoStartWhenMinReached=true` y participantes >= mínimo, pasa a `IN_PROGRESS`.
- **Cancelación por deadline**: Si `registrationDeadline` ha pasado y participantes < mínimo, torneo se cancela.
- **Arranque por deadline**: Si `registrationDeadline` ha pasado y participantes >= mínimo, torneo inicia automáticamente.

**Nota**: Esta automatización funciona en background. No requiere intervención manual. Permite que torneos que cumplen condiciones se inicien sin esperar acción del admin.

### 1.5 Validaciones Reforzadas

#### **En Creación de Torneo** (`CreateTournamentUseCaseImpl`)
- Nombre obligatorio y no vacío.
- Tipo de torneo obligatorio.
- Fechas: `startDate` debe ser >= 48h desde ahora (norma existente reforzada).
- `registrationDeadline` <= `startDate` (no se puede cerrar inscripción después de que arranque).
- `minParticipants` y `maxParticipants` obligatorios y positivos.
- `minParticipants` <= `maxParticipants`.
- Para tipo ELIMINATORIA: `maxParticipants` es potencia de 2.
- Si `autoStartWhenMinReached=true`, el mínimo también debe ser potencia de 2.

#### **En Actualización de Torneo** (`UpdateTournamentUseCaseImpl`)
- No se edita torneo en `IN_PROGRESS`, `FINISHED` o `CANCELLED`.
- Se revalidan invariantes tras cada cambio (min <= max, deadline <= start, etc.).

#### **En Registro de Marcador** (`UpdateMatchUseCaseImpl`)
- Marcadores no negativos.
- No se permite empate en eliminatoria (obligatorio ganador único).
- Partido debe tener ambos jugadores asignados.
- Torneo debe estar en `IN_PROGRESS`.
- Promoción automática del ganador al siguiente partido (si existe).
- Si es final, torneo pasa a `FINISHED`.

### 1.6 Nuevos Endpoints HTTP

#### **POST /api/tournaments/{id}/registration/close**
- Cierra inscripción manualmente.
- Rol: ADMIN.
- Respuesta: 200 con torneo actualizado a status REGISTRATION_CLOSED.
- Errores: 404 (no existe), 409 (estado inválido).

#### **POST /api/tournaments/{id}/start**
- Inicia torneo manualmente.
- Rol: ADMIN.
- Genera bracket automáticamente si aplica.
- Respuesta: 200 con torneo en IN_PROGRESS.
- Errores: 400 (mínimo no alcanzado), 404, 409 (estado inválido).

#### **POST /api/tournaments/{id}/bracket/generate**
- Genera emparejamientos manualmente (útil para revisión antes de iniciar).
- Rol: ADMIN.
- Respuesta: 200 con torneo que contiene los matches.
- Errores: 400 (participantes insuficientes o no potencia de 2), 404, 409 (estado inválido).

### 1.7 Manejo de Excepciones

Se añadió **`TournamentConflictException`** para modelar estados inválidos (409 Conflict). Se integró en `GlobalExceptionHandler` para convertir a respuesta HTTP consistente.

### 1.8 Actualización de Contrato OpenAPI

El archivo `contrato_api_tenis_v220.yaml` fue actualizado:

- **Esquemas**: Añadidos campos `registrationDeadline`, `minParticipants`, `autoStartWhenMinReached` a request/response de torneo.
- **Endpoints nuevos**: Documentados tres POST admin con operationId, parámetros, body (si aplica) y respuestas (200, 400, 401, 403, 404, 409).
- **Correcciones**: Resueltos refs rotos y claves duplicadas de versiones previas del contrato.

### 1.9 Configuración de Seguridad

Se corrigieron los matchers de Spring Security en `SecurityConfig.java`:

- Antes: rutas con `/api/tournaments/` no eran interceptadas correctamente.
- Ahora: se usan wildcard paths (`/api/tournaments/**`) para cubrir subrutas dinámicas (PUT, PATCH, DELETE y nuevas acciones admin).
- Efecto: Todos los endpoints de torneos requieren rol ADMIN excepto los permitAll en públicos.

### 1.10 Habilitación de Scheduler

Se anotó la clase `TenisclubApplication` con `@EnableScheduling` para que Spring Boot ejecute el procesamiento automático de ciclo de vida.

---

## 2. LO QUE NO HEMOS TOCADO (RESPONSABILIDAD DE EQUIPO FRONTEND/PARTICIPANTES)

Los siguientes endpoints **permanecen sin implementar** según acuerdo previo:

### **2.1 POST /api/tournaments/{id}/join** (Inscripción de usuario)
- Permite a socio autenticado inscribirse en torneo.
- Validaciones esperadas:
  - Torneo está en OPEN_REGISTRATION.
  - Cupo disponible (participantes < maxParticipants).
  - Usuario no está ya inscrito (sin duplicados).
  - Verificación de nivel (si el modelo la tuviera, por ahora no).
- Efecto: Suma usuario a lista de participantes.

### **2.2 DELETE /api/tournaments/{id}/leave** (Abandono de torneo)
- Permite a socio darse de baja si faltan > 24h para inicio.
- Libera cupo.

### **2.3 GET /api/tournaments/my-history** (Historial personal)
- Lista torneos donde el usuario es participante.
- Incluye estado de cada torneo.

### **2.4 GET /api/tournaments/{id}/bracket** (Bracket público)
- Devuelve cuadro con estructura árbol legible por frontend.
- Muestra TBD (To Be Determined) en partidos sin jugadores asignados.
- Incluye nombres/apellidos, no solo IDs.

### **2.5 GET /api/tournaments/active** (Torneos activos)
- Filtra OPEN_REGISTRATION e IN_PROGRESS.
- Ordena por fecha de inicio más próxima.

### **2.6 GET /api/tournaments/{id}/standings** (Clasificación)
- Devuelve tabla de puntos para ligas (tipo LIGUILLA).
- Incluye victorias, derrotas, diferencia de sets.

---

## 3. CÓMO HACER PRUEBAS ACTUALMENTE (ADMIN-ONLY)

### 3.1 Requisitos Previos

1. **Backend arrancado** en puerto 8080.
2. **Swagger UI** accesible en `http://localhost:8080/swagger-ui/html`.
3. **Usuario ADMIN** creado y autenticado:
   - POST /api/user/api/v1/auth/register (pública, sin JWT).
   - POST /api/user/auth/login (pública, sin JWT).
   - Guardar token JWT devuelto.
   - Pulsar botón **Authorize** en Swagger y pegar token con prefijo `Bearer `.

### 3.2 Flujo de Prueba Recomendado

#### **Paso 1: Crear Torneo Válido**
```
POST /api/tournaments

Body:
{
  "name": "Torneo Admin Test",
  "location": "Club Central",
  "startDate": "2026-06-25T10:00:00",
  "endDate": "2026-06-30T18:00:00",
  "registrationDeadline": "2026-06-20T23:59:00",
  "minParticipants": 8,
  "maxParticipants": 16,
  "autoStartWhenMinReached": true,
  "type": "ELIMINATORIA",
  "prizes": ["Trofeo", "Medalla"]
}

Esperado: 201 Created
Respuesta incluye:
- id (guardar para siguientes pasos)
- status: "OPEN_REGISTRATION"
- registrationDeadline, minParticipants, maxParticipants visibles
```

**Por qué funciona**: Los campos son válidos (dates futuras, mínimo/máximo lógicos, mínimo es potencia de 2 porque autoStart=true).

#### **Paso 2: Cerrar Inscripción**
```
POST /api/tournaments/{id}/registration/close

Esperado: 200 OK
Respuesta: status ahora es "REGISTRATION_CLOSED"
```

**Por qué funciona**: El torneo estaba en OPEN_REGISTRATION, transición permitida.

#### **Paso 3: Intentar Generar Emparejamientos**
```
POST /api/tournaments/{id}/bracket/generate

Esperado: 400 Bad Request
Mensaje: "Se necesitan al menos 2 participantes para generar emparejamientos."
```

**Por qué devuelve error ahora**: No hay usuarios inscritos aún (eso lo harán vuestros endpoints de inscripción). El sistema valida que exista lista de participantes.

#### **Paso 4: Intentar Iniciar Torneo**
```
POST /api/tournaments/{id}/start

Esperado: 400 Bad Request
Mensaje: "No se puede iniciar el torneo: no se alcanzo el minimo de participantes."
```

**Por qué devuelve error ahora**: Mínimo configurado era 8, tenemos 0 participantes. Es validación de negocio correcta.

#### **Paso 5: Intentar Registrar Marcador**
```
PATCH /api/tournaments/{id}/matches/{matchId}

Body:
{
  "scorePlayer1": 6,
  "scorePlayer2": 4
}

Esperado: 400 Bad Request
Mensaje: "Solo se puede registrar marcador en torneos en curso."
```

**Por qué devuelve error ahora**: El torneo sigue en REGISTRATION_CLOSED, no en IN_PROGRESS. Validación correcta.

### 3.3 Pruebas de Validación (Errores Esperados con Admin)

#### **A. StartDate antes de 48h**
```
POST /api/tournaments

startDate: "2026-05-18T12:00:00" (hoy + 12h)

Esperado: 400 Bad Request
Mensaje: "La fecha de inicio debe ser al menos 48 horas posterior a la fecha actual."
```

#### **B. RegistrationDeadline después de StartDate**
```
registrationDeadline: "2026-06-25T12:00:00"
startDate: "2026-06-20T10:00:00"

Esperado: 400 Bad Request
Mensaje: "La fecha limite de inscripcion debe ser igual o anterior al inicio del torneo."
```

#### **C. MinParticipants > MaxParticipants**
```
minParticipants: 20
maxParticipants: 16

Esperado: 400 Bad Request
Mensaje: "El minimo de participantes no puede ser mayor que el maximo."
```

#### **D. MaxParticipants no potencia de 2 en ELIMINATORIA**
```
maxParticipants: 15
type: "ELIMINATORIA"

Esperado: 400 Bad Request
Mensaje: "Para torneos ELIMINATORY el número de participantes debe ser potencia de 2 (8, 16, 32...)."
```

#### **E. AutoStart=true pero MinParticipants no potencia de 2**
```
minParticipants: 7
maxParticipants: 8
autoStartWhenMinReached: true

Esperado: 400 Bad Request
Mensaje: "Si activas autoarranque por minimo, el minimo de participantes debe ser potencia de 2."
```

#### **F. Cierre de inscripción sobre estado inválido**
```
POST /api/tournaments/{id}/registration/close
(ejecutar dos veces sobre el mismo torneo)

Primera ejecución: 200 OK
Segunda ejecución: 409 Conflict
Mensaje: "Solo se puede cerrar la inscripcion cuando el torneo esta en OPEN_REGISTRATION."
```

### 3.4 Pruebas de Seguridad (Autenticación y Autorización)

#### **Sin Token**
```
POST /api/tournaments

Sin header Authorization

Esperado: 401 Unauthorized
```

#### **Con Token de SOCIO**
```
POST /api/tournaments/{id}/start

Token de usuario con rol SOCIO

Esperado: 403 Forbidden
Mensaje: "Acceso denegado: se requiere rol ADMIN"
```

#### **Endpoints Protegidos**
```
POST /api/tournaments/{id}/registration/close -> requiere ADMIN
POST /api/tournaments/{id}/start -> requiere ADMIN
POST /api/tournaments/{id}/bracket/generate -> requiere ADMIN
PATCH /api/tournaments/{id}/matches/{mId} -> requiere ADMIN
```

---

## 4. QUÉ PASA AHORA vs. CUANDO VUESTROS COMPAÑEROS IMPLEMENTEN INSCRIPCIÓN

### 4.1 Estado Actual (Sin Inscripción Implementada)

| Operación | Resultado Actual | Motivo |
|-----------|------------------|--------|
| Crear torneo | ✅ 201 | Valida fechas y mínimos, genera torneo vacío. |
| Cerrar inscripción | ✅ 200 | Transición de estado, no depende de participantes. |
| Generar emparejamientos | ❌ 400 | No hay participantes, falla validación de lista vacía. |
| Iniciar torneo | ❌ 400 | Mínimo no alcanzado (0 participantes). |
| Registrar marcador | ❌ 400 | Torneo no está IN_PROGRESS aún. |

### 4.2 Estado Esperado (Con Inscripción + Abandono)

Una vez que implementen POST /join, DELETE /leave:

| Operación | Resultado Esperado |
|-----------|-------------------|
| Crear torneo | ✅ 201 |
| Inscriben usuarios (POST /join) | ✅ Usuario sumado a participantes |
| Generar emparejamientos | ✅ 200 | Cuadro generado con usuarios. |
| Iniciar torneo | ✅ 200 | Torneo pasa a IN_PROGRESS, bracket listo. |
| Registrar marcador | ✅ 200 | Ganador promocionado, o torneo FINISHED si es final. |
| Consultar bracket (GET /bracket) | ✅ 200 | Estructura árbol visible. |
| Mi historial (GET /my-history) | ✅ 200 | Torneos donde usuario es participante. |

### 4.3 Automatización (Scheduler)

**Ahora**: No tiene efecto visible porque sin participantes no se alcanzan condiciones.

**Cuando implementen inscripción**:
- Si 8 usuarios se inscriben en un torneo con min=8, autoStart=true, y deadline aún no pasó -> torneo pasa automáticamente a IN_PROGRESS sin que admin haga nada (en el ciclo de scheduler cada 60s).
- Si deadline pasa sin mínimo -> torneo se cancela automáticamente.
- Si deadline pasa con mínimo -> torneo arranca automáticamente.

---

## 5. DETALLES DE IMPLEMENTACIÓN TÉCNICA

### 5.1 Arquitetura Hexagonal Reforzada

Los nuevos componentes siguen el patrón establecido:

- **Puertos de entrada** (casos de uso): 
  - `CloseTournamentRegistrationUseCase.java`
  - `StartTournamentUseCase.java`
  - `GenerateTournamentBracketUseCase.java`
- **Implementaciones** (servicios en `application/usecases/`):
  - `CloseTournamentRegistrationUseCaseImpl.java`
  - `StartTournamentUseCaseImpl.java`
  - `GenerateTournamentBracketUseCaseImpl.java`
  - `TournamentBracketService.java` (servicio de dominio sin interfaz, reutilizable)
  - `TournamentLifecycleScheduler.java` (componente planificado)
- **Adaptadores HTTP**: Nuevos métodos en `TournamentController.java`
- **Adaptador de persistencia**: Método `findAll()` añadido a `TournamentAdapter.java`

### 5.2 Mapeo de Dominio

El modelo de dominio (`Tournament.java`) actúa como raíz de agregado:
- Contiene lista de `Match` embebida (no referencia externa).
- Métodos auxiliares: `getParticipantCount()`, `hasValidParticipantCount()`.
- Campos nuevos: `registrationDeadline`, `minParticipants`, `autoStartWhenMinReached`.

Mapeo transparente via MapStruct (`TournamentMapper.java`):
- Dominio ↔ Documento Mongo (`TournamentDocument.java`).
- Dominio ↔ DTO respuesta (`TournamentResponseDTO.java`).

### 5.3 Validaciones en Capas

| Capa | Qué Valida | Ejemplo |
|------|-----------|---------|
| DTO | Tipo JSON | Solo si request es interpretable. |
| Controlador | Parsing | Convierte string de tipo a enum. |
| Caso de Uso | Reglas de negocio | Mínimo/máximo, potencia de 2, fechas. |
| Excepción | Mapeo HTTP | TournamentBadRequestException → 400, TournamentConflictException → 409. |

### 5.4 Encadenamiento de Partidos (Bracket Algorithm)

Ejemplo con 4 participantes:

```
Ronda 1 (Round 1):
  Match m1: [Jugador A vs Jugador B] nextMatchId=m3
  Match m2: [Jugador C vs Jugador D] nextMatchId=m3

Ronda 2 (Round 2, Final):
  Match m3: [TBD vs TBD] isFinal=true
    - Si m1 gana A, m3.player1 = A
    - Si m2 gana C, m3.player2 = C
    - Resultado m3 determina campeón y finaliza torneo
```

### 5.5 Automatización del Scheduler

Corre cada 60 segundos (configurable en `@Scheduled(fixedDelay = 60000)`):

```java
for (Tournament t : repositorio.findAll()) {
  if (autoStart && participantes >= mínimo) {
    iniciar(t);  // Pasa a IN_PROGRESS
  }
  if (deadline pasada && participantes < mínimo) {
    cancelar(t);  // Pasa a CANCELLED
  }
  if (deadline pasada && participantes >= mínimo) {
    iniciar(t);  // Pasa a IN_PROGRESS
  }
}
```

---

## 6. COMENTARIOS EN CÓDIGO

Todos los archivos nuevos y modificados incluyen comentarios explicativos en línea:
- Métodos principales documentados con su propósito.
- Lógica compleja anotada paso a paso.
- Excepciones clarificadas con el motivo de lanzamiento.

El contrato OpenAPI (`contrato_api_tenis_v220.yaml`) **no incluye comentarios adicionales** por ser documento de especificación de cliente.

---

## 7. VERIFICACIÓN Y COMPILACIÓN

- **Build limpio ejecutado**: `./mvnw clean compile` sin errores.
- **Inyección de dependencias validada**: Spring Boot resuelve todos los beans.
- **MapStruct compiló correctamente**: Mapeos automáticos funcionales.

---

## 8. SIGUIENTE FASE: VUESTROS ENDPOINTS

Cuando implementéis inscripción/abandono/historial/bracket/standings/clasificación:

1. **POST /api/tournaments/{id}/join**: Sumar usuario a participantes.
   - Validar que torneo esté en OPEN_REGISTRATION.
   - Validar que cupo esté disponible.
   - Validar que usuario no esté ya inscrito.
2. **DELETE /api/tournaments/{id}/leave**: Quitar usuario de participantes.
   - Validar que falten > 24h para inicio.
   - Liberar cupo automáticamente.
3. **GET /api/tournaments/my-history**: Filtrar torneos donde usuario es participante.
4. **GET /api/tournaments/{id}/bracket**: Transformar estructura interna a árbol JSON legible.
5. **GET /api/tournaments/active**: Filtrar por estado y ordenar.
6. **GET /api/tournaments/{id}/standings**: Para ligas, calcular tabla de puntos.

**Nota importante**: Al añadir participantes via vuestros endpoints, el scheduler detectará automáticamente:
- Si se alcanza mínimo con autoStart=true → Torneo arranca.
- Si se supera deadline con mínimo → Torneo arranca.
- Si se supera deadline sin mínimo → Torneo se cancela.

No necesitaréis tocar el scheduler, funciona automáticamente.

---

## 9. CONTRATO ACTUALIZADO

El archivo `contrato_api_tenis_v220.yaml` incluye:

**Nuevos Esquemas** (componentes.schemas):
- `CreateTournamentRequestDTO`: Con registrationDeadline, minParticipants, autoStartWhenMinReached.
- `UpdateTournamentRequestDTO`: Mismo contenido para edición.
- `TournamentResponseDTO`: Incluye todos los nuevos campos.

**Nuevos Endpoints** (/paths):
- POST /api/tournaments/{id}/registration/close
- POST /api/tournaments/{id}/start
- POST /api/tournaments/{id}/bracket/generate

**Códigos de Error Documentados**:
- 200: Éxito.
- 400: Validación de negocio fallida.
- 401: Sin token JWT.
- 403: Token válido pero sin rol ADMIN.
- 404: Recurso no encontrado.
- 409: Estado inválido para operación.

---

## Conclusión

La implementación entrega un núcleo robusto de administración de torneos con automatización, validaciones estrictas y manejo de errores profesional. Queda abierta la vía para que vuestro equipo implemente los endpoints de participación de usuarios, completando el flujo end-to-end. El scheduler está listo para activar automáticamente los torneos cuando se cumplan las condiciones sin intervención manual.

