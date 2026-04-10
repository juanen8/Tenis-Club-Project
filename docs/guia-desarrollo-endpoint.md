# Guia paso a paso: Desarrollo de un Endpoint en Arquitectura Hexagonal

## Indice

1. [Vision general de la arquitectura](#1-vision-general-de-la-arquitectura)
2. [Estructura de carpetas](#2-estructura-de-carpetas)
3. [Paso 1 - Modelo de dominio](#3-paso-1---modelo-de-dominio)
4. [Paso 2 - Puerto de entrada (Use Case)](#4-paso-2---puerto-de-entrada-use-case)
5. [Paso 3 - Puerto de salida (Repository)](#5-paso-3---puerto-de-salida-repository)
6. [Paso 4 - Implementacion del caso de uso](#6-paso-4---implementacion-del-caso-de-uso)
7. [Paso 5 - DTOs de entrada y salida](#7-paso-5---dtos-de-entrada-y-salida)
8. [Paso 6 - Documento MongoDB](#8-paso-6---documento-mongodb)
9. [Paso 7 - Repositorio MongoDB (Spring Data)](#9-paso-7---repositorio-mongodb-spring-data)
10. [Paso 8 - Mapper (MapStruct)](#10-paso-8---mapper-mapstruct)
11. [Paso 9 - Adapter (implementacion del puerto de salida)](#11-paso-9---adapter-implementacion-del-puerto-de-salida)
12. [Paso 10 - Controller (endpoint REST)](#12-paso-10---controller-endpoint-rest)
13. [Flujo completo de una peticion](#13-flujo-completo-de-una-peticion)
14. [Como probar el endpoint](#14-como-probar-el-endpoint)

---

## 1. Vision general de la arquitectura

Este proyecto sigue la **Arquitectura Hexagonal** (tambien llamada Ports & Adapters). La idea central es
que la logica de negocio (dominio) no depende de ningun framework ni base de datos. Se comunica con el
exterior a traves de **puertos** (interfaces) e **adaptadores** (implementaciones concretas).

```
                  ┌──────────────────────────────────────────┐
   HTTP Request   │            INFRAESTRUCTURA               │
   ───────────►   │                                          │
                  │  ┌────────────┐      ┌───────────────┐   │
                  │  │ Controller │      │ MongoAdapter   │   │
                  │  │ (Adapter   │      │ (Adapter       │   │
                  │  │  de        │      │  de            │   │
                  │  │  entrada)  │      │  salida)       │   │
                  │  └─────┬──────┘      └───────▲────────┘   │
                  │        │                     │            │
                  └────────┼─────────────────────┼────────────┘
                           │                     │
                  ┌────────▼─────────────────────┼────────────┐
                  │        DOMINIO                            │
                  │                                           │
                  │  ┌──────────┐    ┌─────────────────────┐  │
                  │  │ Puerto   │    │ Puerto de salida    │  │
                  │  │ de       │    │ (UserRepository)    │  │
                  │  │ entrada  │    │ = interfaz          │  │
                  │  │ (UseCase)│    └─────────────────────┘  │
                  │  └──────────┘                             │
                  │                                           │
                  │  ┌──────────────────────────────────────┐ │
                  │  │ Modelo de dominio (User)             │ │
                  │  └──────────────────────────────────────┘ │
                  │                                           │
                  └───────────────────────────────────────────┘
```

### Regla de dependencia

Las flechas de dependencia en el codigo siempre apuntan **hacia el dominio**:

- El Controller conoce al UseCase (interfaz del dominio), pero el dominio no sabe que existe un Controller.
- El MongoAdapter conoce al UserRepository (interfaz del dominio), pero el dominio no sabe que se usa MongoDB.

Esto permite cambiar la base de datos o el tipo de API sin tocar la logica de negocio.

---

## 2. Estructura de carpetas

```
src/main/java/com/zaitec/tenisclub/
│
├── dominio/                              ← CAPA DE DOMINIO (pura, sin frameworks)
│   ├── model/
│   │   └── User.java                    ← Entidad de dominio
│   └── ports/
│       ├── in/
│       │   └── RegistrarUserUseCase.java ← Puerto de entrada (interfaz)
│       └── out/
│           └── UserRepository.java       ← Puerto de salida (interfaz)
│
├── application/                          ← CAPA DE APLICACION
│   └── usecases/
│       └── RegistrarUserUseCaseImpl.java ← Implementacion de la logica de negocio
│
└── infrastructure/                       ← CAPA DE INFRAESTRUCTURA
    ├── in/controller/                    ← Adaptadores de ENTRADA
    │   ├── UserController.java           ← Endpoint REST
    │   └── dto/
    │       └── UserRequestDTO.java       ← DTO de entrada (lo que envia el cliente)
    └── out/persistence/                  ← Adaptadores de SALIDA
        ├── dto/
        │   └── UserResponseDTO.java      ← DTO de respuesta (lo que devolvemos al cliente)
        └── mongo/
            ├── adapters/
            │   └── UserMongoAdapter.java  ← Implementacion concreta del puerto de salida
            ├── document/
            │   └── UserDocument.java      ← Representacion del dato en MongoDB
            ├── mappers/
            │   └── UserMapper.java        ← Conversiones automaticas (MapStruct)
            └── repository/
                └── UserMongoRepository.java ← Interfaz de Spring Data MongoDB
```

---

## 3. Paso 1 - Modelo de dominio

> **Archivo:** `dominio/model/User.java`

El modelo de dominio es la representacion pura de nuestra entidad. No tiene anotaciones de base de datos
ni de ningun framework de persistencia. Solo Lombok para evitar boilerplate.

```java
package com.zaitec.tenisclub.dominio.model;

import lombok.*;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class User {
    private String id;
    private String userName;
    private String email;
    private String password;
}
```

### Que hace cada anotacion de Lombok

| Anotacion            | Genera automaticamente                                    |
|----------------------|-----------------------------------------------------------|
| `@Data`              | Getters, setters, `toString()`, `equals()`, `hashCode()`  |
| `@NoArgsConstructor` | Constructor sin argumentos (necesario para MapStruct)      |
| `@AllArgsConstructor`| Constructor con todos los campos (para crear instancias comodamente) |

### Por que no tiene anotaciones de BD?

Porque el dominio no debe saber donde se guarda. Hoy es MongoDB, manana podria ser PostgreSQL.
La conversion se hace en otra capa (infraestructura).

---

## 4. Paso 2 - Puerto de entrada (Use Case)

> **Archivo:** `dominio/ports/in/RegistrarUserUseCase.java`

Un **puerto de entrada** define _que puede hacer_ la aplicacion. Es una interfaz que vive en el dominio.

```java
package com.zaitec.tenisclub.dominio.ports.in;

import com.zaitec.tenisclub.dominio.model.User;

public interface RegistrarUserUseCase {
    User crearUser(User user);
}
```

### Reglas

- Solo trabaja con objetos del **dominio** (`User`), nunca con DTOs ni documentos.
- Define la operacion de negocio: "registrar un usuario".
- Quien la llama: el Controller (adaptador de entrada).
- Quien la implementa: la clase en la capa `application/usecases/`.

---

## 5. Paso 3 - Puerto de salida (Repository)

> **Archivo:** `dominio/ports/out/UserRepository.java`

Un **puerto de salida** define _que necesita_ el dominio del mundo exterior (en este caso, persistencia).

```java
package com.zaitec.tenisclub.dominio.ports.out;

import com.zaitec.tenisclub.dominio.model.User;

import java.util.Optional;

public interface UserRepository {
    User guardar(User user);
    Optional<User> buscarPorEmail(String email);
}
```

### Reglas

- Solo trabaja con objetos del **dominio**.
- No menciona MongoDB, JPA, ni ningun framework.
- Quien la llama: el caso de uso (`RegistrarUserUseCaseImpl`).
- Quien la implementa: el adaptador de salida (`UserMongoAdapter`).

### Por que Optional?

`buscarPorEmail` devuelve `Optional<User>` porque puede que el usuario no exista. Esto obliga al
que llama a manejar ambos casos (presente/ausente) de forma segura, sin riesgo de `NullPointerException`.

---

## 6. Paso 4 - Implementacion del caso de uso

> **Archivo:** `application/usecases/RegistrarUserUseCaseImpl.java`

Aqui vive la **logica de negocio**. Implementa el puerto de entrada y usa el puerto de salida.

```java
package com.zaitec.tenisclub.application.usecases;

import com.zaitec.tenisclub.dominio.model.User;
import com.zaitec.tenisclub.dominio.ports.in.RegistrarUserUseCase;
import com.zaitec.tenisclub.dominio.ports.out.UserRepository;
import org.springframework.stereotype.Service;

@Service
public class RegistrarUserUseCaseImpl implements RegistrarUserUseCase {

    private final UserRepository userRepository;

    public RegistrarUserUseCaseImpl(UserRepository userRepository) {
        this.userRepository = userRepository;
    }

    @Override
    public User crearUser(User user) {
        // Regla de negocio: no permitir emails duplicados
        if (userRepository.buscarPorEmail(user.getEmail()).isPresent()) {
            throw new RuntimeException("Ya existe un usuario con el email: " + user.getEmail());
        }

        return userRepository.guardar(user);
    }
}
```

### Desglose

1. **`@Service`**: Le dice a Spring que esta clase es un bean gestionado (se puede inyectar en otros sitios).
2. **Inyeccion por constructor**: Recibe `UserRepository` (la interfaz, no la implementacion concreta).
   Spring automaticamente inyecta `UserMongoAdapter` porque es la unica clase que implementa esa interfaz.
3. **Regla de negocio**: Antes de guardar, verifica que no exista otro usuario con el mismo email.
4. **Persistencia**: Delega el guardado al puerto de salida. No sabe _como_ se guarda.

### Que reglas de negocio podrian ir aqui?

- Validar que el email tenga formato correcto.
- Verificar que la contrasena cumpla requisitos minimos.
- Comprobar unicidad de campos.
- Cualquier logica que no dependa de la infraestructura.

---

## 7. Paso 5 - DTOs de entrada y salida

Los DTOs (Data Transfer Objects) son los objetos que viajan entre el cliente y el servidor.
**No son el modelo de dominio**. Permiten controlar exactamente que datos entran y que datos salen.

### DTO de entrada (Request)

> **Archivo:** `infrastructure/in/controller/dto/UserRequestDTO.java`

```java
package com.zaitec.tenisclub.infrastructure.in.controller.dto;

import lombok.Data;

@Data
public class UserRequestDTO {
    private String userName;
    private String email;
    private String password;
}
```

Es lo que el cliente envia en el body del request. **No tiene `id`** porque el id lo genera MongoDB.

### DTO de salida (Response)

> **Archivo:** `infrastructure/out/persistence/dto/UserResponseDTO.java`

```java
package com.zaitec.tenisclub.infrastructure.out.persistence.dto;

import lombok.AllArgsConstructor;
import lombok.Data;

@Data
@AllArgsConstructor
public class UserResponseDTO {
    private String id;
    private String userName;
    private String email;
}
```

Es lo que devolvemos al cliente. **No incluye `password`** por seguridad: nunca debemos exponer
la contrasena en las respuestas de la API.

### Por que no usar el modelo de dominio directamente?

| Sin DTOs (mala practica)                     | Con DTOs (buena practica)                     |
|----------------------------------------------|-----------------------------------------------|
| Se expone el password en la respuesta        | Se controla que campos se envian              |
| Cambiar el dominio rompe la API              | El dominio puede evolucionar independientemente|
| El cliente puede enviar campos no deseados   | Solo aceptamos los campos definidos           |

---

## 8. Paso 6 - Documento MongoDB

> **Archivo:** `infrastructure/out/persistence/mongo/document/UserDocument.java`

Esta clase representa como se almacena el dato en MongoDB. Es exclusiva de la capa de infraestructura.

```java
package com.zaitec.tenisclub.infrastructure.out.persistence.mongo.document;

import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.index.Indexed;
import org.springframework.data.mongodb.core.mapping.Document;

@Document(collection = "users")
@Data
@NoArgsConstructor
public class UserDocument {

    @Id
    private String id;
    private String userName;
    @Indexed(unique = true)
    private String email;
    private String password;
}
```

### Anotaciones clave

| Anotacion                  | Funcion                                                         |
|----------------------------|-----------------------------------------------------------------|
| `@Document(collection=..)` | Indica que esta clase se mapea a la coleccion `users` de MongoDB|
| `@Id`                      | Marca el campo como el identificador unico del documento         |
| `@Indexed(unique = true)`  | Crea un indice unico en MongoDB para evitar emails duplicados    |
| `@NoArgsConstructor`       | Constructor vacio, necesario para que Spring Data lo instancie   |

---

## 9. Paso 7 - Repositorio MongoDB (Spring Data)

> **Archivo:** `infrastructure/out/persistence/mongo/repository/UserMongoRepository.java`

Spring Data MongoDB genera automaticamente la implementacion de las consultas a partir de los nombres
de los metodos.

```java
package com.zaitec.tenisclub.infrastructure.out.persistence.mongo.repository;

import com.zaitec.tenisclub.infrastructure.out.persistence.mongo.document.UserDocument;
import org.springframework.data.mongodb.repository.MongoRepository;

import java.util.Optional;

public interface UserMongoRepository extends MongoRepository<UserDocument, String> {
    Optional<UserDocument> findByEmail(String email);
}
```

### Como funciona la magia

- `MongoRepository<UserDocument, String>`: Hereda metodos como `save()`, `findById()`, `findAll()`, `deleteById()`.
  - Primer generico: el tipo de documento (`UserDocument`).
  - Segundo generico: el tipo del id (`String`).
- `findByEmail(String email)`: Spring Data analiza el nombre del metodo y genera la query automaticamente.
  Equivale a: `db.users.find({ email: "valor" })`.

### Otros ejemplos de metodos que podrias agregar

```java
Optional<UserDocument> findByUserName(String userName);
List<UserDocument> findByUserNameContaining(String fragmento);
boolean existsByEmail(String email);
```

No necesitas escribir la query: Spring Data la deduce del nombre del metodo.

---

## 10. Paso 8 - Mapper (MapStruct)

> **Archivo:** `infrastructure/out/persistence/mongo/mappers/UserMapper.java`

MapStruct genera automaticamente el codigo para convertir entre `User` (dominio) y `UserDocument` (MongoDB).

```java
package com.zaitec.tenisclub.infrastructure.out.persistence.mongo.mappers;

import com.zaitec.tenisclub.dominio.model.User;
import com.zaitec.tenisclub.infrastructure.out.persistence.mongo.document.UserDocument;
import org.mapstruct.Mapper;

@Mapper(componentModel = "spring")
public interface UserMapper {
    UserDocument toDocument(User user);
    User toDomain(UserDocument document);
}
```

### Como funciona

1. **Solo defines la interfaz** con los metodos de conversion.
2. **MapStruct genera la implementacion** en tiempo de compilacion (no en tiempo de ejecucion).
3. `componentModel = "spring"` hace que la implementacion generada sea un `@Component` de Spring, permitiendo inyectarla.
4. Los campos se mapean por **nombre**: `User.email` se copia a `UserDocument.email` automaticamente.

### Requisitos para que funcione

- Los campos deben tener el **mismo nombre** en ambas clases, o usar `@Mapping` para indicar la correspondencia.
- Las clases destino necesitan un **constructor sin argumentos** y **setters** (los genera `@Data` de Lombok).
- En `pom.xml` deben estar configurados `mapstruct-processor` y `lombok-mapstruct-binding` en los annotation processors.

---

## 11. Paso 9 - Adapter (implementacion del puerto de salida)

> **Archivo:** `infrastructure/out/persistence/mongo/adapters/UserMongoAdapter.java`

El adapter es la pieza que **conecta el dominio con MongoDB**. Implementa la interfaz `UserRepository` (del dominio)
y usa las herramientas de infraestructura (Spring Data, MapStruct) para hacerlo.

```java
package com.zaitec.tenisclub.infrastructure.out.persistence.mongo.adapters;

import com.zaitec.tenisclub.dominio.model.User;
import com.zaitec.tenisclub.dominio.ports.out.UserRepository;
import com.zaitec.tenisclub.infrastructure.out.persistence.mongo.document.UserDocument;
import com.zaitec.tenisclub.infrastructure.out.persistence.mongo.mappers.UserMapper;
import com.zaitec.tenisclub.infrastructure.out.persistence.mongo.repository.UserMongoRepository;
import org.springframework.stereotype.Component;

import java.util.Optional;

@Component
public class UserMongoAdapter implements UserRepository {

    private final UserMongoRepository mongoRepository;
    private final UserMapper mapper;

    public UserMongoAdapter(UserMongoRepository mongoRepository, UserMapper mapper) {
        this.mongoRepository = mongoRepository;
        this.mapper = mapper;
    }

    @Override
    public User guardar(User user) {
        UserDocument doc = mapper.toDocument(user);       // Dominio -> Documento
        UserDocument savedDoc = mongoRepository.save(doc); // Guardar en MongoDB
        return mapper.toDomain(savedDoc);                  // Documento -> Dominio
    }

    @Override
    public Optional<User> buscarPorEmail(String email) {
        return mongoRepository.findByEmail(email)
                .map(mapper::toDomain);                    // Documento -> Dominio (si existe)
    }
}
```

### Flujo del metodo `guardar`

```
User (dominio)                                    User (dominio)
     │                                                 ▲
     ▼  mapper.toDocument(user)                        │  mapper.toDomain(savedDoc)
UserDocument ──────► mongoRepository.save() ──────► UserDocument (con id generado)
```

### Por que `@Component` y no `@Repository`?

Ambos funcionan. `@Component` es mas generico. `@Repository` anade traduccion automatica de excepciones
de persistencia a excepciones de Spring, lo cual puede ser util si quieres un manejo de errores mas fino.

---

## 12. Paso 10 - Controller (endpoint REST)

> **Archivo:** `infrastructure/in/controller/UserController.java`

El Controller es el **adaptador de entrada**. Recibe la peticion HTTP, la transforma al lenguaje del
dominio, llama al caso de uso, y devuelve la respuesta en formato DTO.

```java
package com.zaitec.tenisclub.infrastructure.in.controller;

import com.zaitec.tenisclub.dominio.model.User;
import com.zaitec.tenisclub.dominio.ports.in.RegistrarUserUseCase;
import com.zaitec.tenisclub.infrastructure.in.controller.dto.UserRequestDTO;
import com.zaitec.tenisclub.infrastructure.out.persistence.dto.UserResponseDTO;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/user")
public class UserController {

    private final RegistrarUserUseCase registrarUserUseCase;

    public UserController(RegistrarUserUseCase registrarUserUseCase) {
        this.registrarUserUseCase = registrarUserUseCase;
    }

    @PostMapping
    public ResponseEntity<UserResponseDTO> crearUser(@RequestBody UserRequestDTO request) {
        // 1. DTO de entrada -> Modelo de dominio
        User user = new User(null, request.getUserName(), request.getEmail(), request.getPassword());

        // 2. Ejecutar logica de negocio
        User nuevoUser = registrarUserUseCase.crearUser(user);

        // 3. Modelo de dominio -> DTO de respuesta
        UserResponseDTO response = new UserResponseDTO(
                nuevoUser.getId(),
                nuevoUser.getUserName(),
                nuevoUser.getEmail()
        );

        // 4. Devolver respuesta con status 201 Created
        return new ResponseEntity<>(response, HttpStatus.CREATED);
    }
}
```

### Desglose del endpoint

| Elemento                       | Significado                                                   |
|--------------------------------|---------------------------------------------------------------|
| `@RestController`              | Indica que esta clase maneja peticiones HTTP y devuelve JSON   |
| `@RequestMapping("/api/user")` | Prefijo de ruta para todos los endpoints de esta clase         |
| `@PostMapping`                 | Este metodo responde a `POST /api/user`                        |
| `@RequestBody`                 | Spring deserializa el JSON del body en un `UserRequestDTO`     |
| `ResponseEntity<T>`           | Permite controlar el status HTTP de la respuesta                |
| `HttpStatus.CREATED`          | Status 201, indica que se creo un recurso nuevo                 |

### Importante: el Controller NO contiene logica de negocio

El Controller solo hace tres cosas:
1. **Convertir** el DTO de entrada al modelo de dominio.
2. **Delegar** al caso de uso.
3. **Convertir** el resultado al DTO de respuesta.

Si necesitas agregar una validacion como "el email no puede estar repetido", eso va en el **caso de uso**,
nunca en el Controller.

---

## 13. Flujo completo de una peticion

Cuando el cliente hace `POST /api/user`, esto es lo que ocurre paso a paso:

```
Cliente (Postman, frontend, etc.)
  │
  │  POST /api/user
  │  Body: { "userName": "juan", "email": "juan@mail.com", "password": "123456" }
  │
  ▼
┌─────────────────────────────────────────────────────────────────────────┐
│ 1. UserController.crearUser(UserRequestDTO)                             │
│    - Spring deserializa el JSON en un UserRequestDTO                    │
│    - Convierte UserRequestDTO → User (dominio)                          │
│    - Llama a registrarUserUseCase.crearUser(user)                       │
└────────────────────────────┬────────────────────────────────────────────┘
                             │
                             ▼
┌─────────────────────────────────────────────────────────────────────────┐
│ 2. RegistrarUserUseCaseImpl.crearUser(User)                             │
│    - Llama a userRepository.buscarPorEmail("juan@mail.com")             │
│    - Si ya existe → lanza RuntimeException                              │
│    - Si no existe → llama a userRepository.guardar(user)                │
└────────────────────────────┬────────────────────────────────────────────┘
                             │
                             ▼
┌─────────────────────────────────────────────────────────────────────────┐
│ 3. UserMongoAdapter.guardar(User)                                       │
│    - mapper.toDocument(user) → convierte User a UserDocument            │
│    - mongoRepository.save(doc) → guarda en la coleccion "users"         │
│    - mapper.toDomain(savedDoc) → convierte UserDocument a User          │
│    - Devuelve el User con el id generado por MongoDB                    │
└────────────────────────────┬────────────────────────────────────────────┘
                             │
                             ▼
┌─────────────────────────────────────────────────────────────────────────┐
│ 4. UserController (continuacion)                                        │
│    - Recibe el User con id                                              │
│    - Convierte User → UserResponseDTO (sin password)                    │
│    - Devuelve ResponseEntity con status 201 y el DTO                    │
└────────────────────────────┬────────────────────────────────────────────┘
                             │
                             ▼
Cliente recibe:
  Status: 201 Created
  Body: { "id": "6648a...", "userName": "juan", "email": "juan@mail.com" }
```

---

## 14. Como probar el endpoint

### Requisitos previos

1. Tener **MongoDB** corriendo en `localhost:27017`.
2. Ejecutar la aplicacion:
   ```bash
   ./mvnw spring-boot:run
   ```

### Con cURL

```bash
curl -X POST http://localhost:8080/api/user \
  -H "Content-Type: application/json" \
  -d '{
    "userName": "juan",
    "email": "juan@mail.com",
    "password": "123456"
  }'
```

### Con Postman

1. Metodo: **POST**
2. URL: `http://localhost:8080/api/user`
3. Headers: `Content-Type: application/json`
4. Body (raw → JSON):
   ```json
   {
     "userName": "juan",
     "email": "juan@mail.com",
     "password": "123456"
   }
   ```

### Respuesta esperada (201 Created)

```json
{
  "id": "6648a1b2c3d4e5f6a7b8c9d0",
  "userName": "juan",
  "email": "juan@mail.com"
}
```

### Error esperado (email duplicado)

Si envias el mismo email dos veces, recibiras un error 500 con el mensaje:
`"Ya existe un usuario con el email: juan@mail.com"`

### Swagger UI

La documentacion interactiva de la API esta disponible en:
```
http://localhost:8080/swagger-ui/index.html
```

---

## Checklist para crear un nuevo endpoint

Cuando necesites crear otro endpoint (por ejemplo, registrar una pista de tenis), sigue estos pasos en orden:

- [ ] **1. Modelo de dominio** → `dominio/model/NuevaEntidad.java`
- [ ] **2. Puerto de entrada** → `dominio/ports/in/NuevoUseCase.java` (interfaz)
- [ ] **3. Puerto de salida** → `dominio/ports/out/NuevoRepository.java` (interfaz)
- [ ] **4. Caso de uso** → `application/usecases/NuevoUseCaseImpl.java` (implementacion con `@Service`)
- [ ] **5. DTOs** → `infrastructure/in/controller/dto/NuevoRequestDTO.java` y `NuevoResponseDTO.java`
- [ ] **6. Documento** → `infrastructure/out/persistence/mongo/document/NuevoDocument.java`
- [ ] **7. Repositorio Spring Data** → `infrastructure/out/persistence/mongo/repository/NuevoMongoRepository.java`
- [ ] **8. Mapper** → `infrastructure/out/persistence/mongo/mappers/NuevoMapper.java`
- [ ] **9. Adapter** → `infrastructure/out/persistence/mongo/adapters/NuevoMongoAdapter.java`
- [ ] **10. Controller** → `infrastructure/in/controller/NuevoController.java`
