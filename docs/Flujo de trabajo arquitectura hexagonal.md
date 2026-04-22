
El flujo sigue una regla de oro: **La dependencia siempre va hacia el Dominio.**

### 1. Capa de Infraestructura (Adaptador de Entrada)

Todo empieza en `infrastructure/in/controller`.
* **Archivo:** `UserController.java`
* **Qué hace:** Es la "puerta" de tu aplicación. Recibe una petición HTTP (un JSON).
* **El flujo:** El Controller recibe un `UserRequestDTO`, lo valida y llama al **Caso de Uso** (la interfaz que está en el dominio).
* **Importante:** El controlador no sabe si usas MongoDB o MySQL, solo sabe que tiene que llamar a una función para "Registrar Usuario".

### 2. Capa de Dominio (Puertos de Entrada)

Aquí entramos al "corazón" del sistema: `dominio/ports/in`.
* **Archivo:** `RegistrarUserUseCase.java` (Interfaz)
* **Qué hace:** Es un contrato. Define **qué** puede hacer la aplicación (ej: "Se puede registrar un usuario").
* **Por qué existe:** Para que el controlador no dependa de la implementación real, sino de una definición.

### 3. Capa de Aplicación (Casos de Uso)

Ubicada en `application/usecases`.
* **Archivo:** `RegistrarUserUseCaseImpl.java`
* **Qué hace:** Aquí está la **lógica de negocio**. 
    1.  Recibe los datos.
    2.  Llama al modelo de dominio (`User.java`) para crearlo.
    3.  Llama al **Puerto de Salida** (`UserRepository`) para guardarlo.
* **Dato clave:** Esta capa coordina todo pero sigue sin saber nada de bases de datos.

### 4. Capa de Dominio (Puertos de Salida)

Ubicada en `dominio/ports/out`.
* **Archivo:** `UserRepository.java` (Interfaz)
* **Qué hace:** Es otro contrato. El dominio dice: "Yo necesito alguien que sepa guardar un `User` en algún sitio". 

### 5. Capa de Infraestructura (Adaptador de Salida)

Aquí es donde ocurre la magia de MongoDB en `infrastructure/out/persistence/mongo`.
* **Archivos:** `UserMongoAdapter.java` y `UserDocument.java`.
* **Qué hace:** Aquí es donde vive **MongoDB**. 
    1.  El `UserMongoAdapter` implementa la interfaz `UserRepository`.
    2.  Convierte tu objeto de dominio (`User`) en un objeto de base de datos (`UserDocument`) usando el `UserMapper`.
    3.  Lo guarda físicamente en la base de datos usando `UserMongoRepository`.

### Resumen del viaje del dato:

1.  **JSON** llega al `UserController` (Infra-In).
2.  El Controller lo pasa al `RegistrarUserUseCaseImpl` (Aplicación).
3.  El Caso de Uso crea un objeto `User` (Dominio).
4.  El Caso de Uso llama a `UserRepository.guardar(user)` (Puerto Out).
5.  El `UserMongoAdapter` (Infra-Out) recibe ese `User`, lo transforma en `UserDocument` y **¡PUM!** se guarda en **MongoDB**.

### ¿Para qué sirve cada carpeta según tu estructura?
* **`dominio/model`**: Contiene la esencia (la clase `User`). No tiene anotaciones de frameworks.
* **`dominio/ports`**: Las "reglas de comunicación" (Interfaces).
* **`application/usecases`**: La "orquesta" que manda a cada uno qué hacer.
* **`infrastructure`**: Todo lo que es "externo": la Web (Controllers) y la Base de Datos (Mongo).



Explicación paso a paso, comunación entre carpetas;

### 1. La Capa de Infraestructura (Adaptador de Entrada)

**Carpeta:** `infrastructure/in/controller`
Aquí es donde "golpea" la petición del mundo exterior.
* **Para qué sirve:** Es el **Adaptador de Entrada**. Transforma una petición HTTP (un JSON que envía el usuario) en algo que tu aplicación entienda.
* **Paso a paso:** El `UserController` recibe un `UserRequestDTO`. Este archivo es solo un "cubo" para transportar datos. El controlador no decide si el usuario puede registrarse o no; simplemente le pasa la pelota al siguiente nivel.

### 2. El Puerto de Entrada (La Interfaz)

**Carpeta:** `dominio/ports/in`
* **Para qué sirve:** Es una **Interfaz**. Define **qué** se puede hacer.
* **Paso a paso:** El controlador llama a `RegistrarUserUseCase`. Como es una interfaz, el controlador no sabe *cómo* se hace el registro, solo sabe que existe un método llamado `registrar()`. Esto permite que si mañana cambias la lógica, el controlador no tenga que cambiar.

### 3. El Caso de Uso (Lógica de Aplicación)

**Carpeta:** `application/usecases`
Aquí es donde vive el "Cerebro" de esa acción específica.
* **Para qué sirve:** Implementa la interfaz anterior (`RegistrarUserUseCaseImpl`). Aquí es donde pones las reglas: "¿El email ya existe?", "¿La contraseña es segura?".
* **Paso a paso:** 1. Recibe los datos del controlador.
    2. Crea una instancia del **Modelo de Dominio** (`User.java`).
    3. Si todo está bien, le dice al "Puerto de Salida" que guarde al usuario.


### 4. El Modelo de Dominio (El Corazón)

**Carpeta:** `dominio/model`
* **Para qué sirve:** Es la clase `User.java`. Es **Java puro**.
* **Regla de oro:** No debe tener anotaciones de Jackson (`@JsonProperty`) ni de MongoDB (`@Document`). Es una representación conceptual de un Usuario en tu negocio.

### 5. El Puerto de Salida (La Interfaz de Persistencia)

**Carpeta:** `dominio/ports/out`
* **Para qué sirve:** Es otra interfaz, normalmente llamada `UserRepository`. 
* **Paso a paso:** El Caso de Uso dice: "Necesito guardar esto", y llama a `userRepository.guardar(user)`. El Caso de Uso no sabe que existe MongoDB; solo sabe que existe alguien que sabe guardar datos.

### 6. El Adaptador de Salida (Infraestructura de Persistencia)

**Carpeta:** `infrastructure/out/persistence/mongo`
Aquí es donde la teoría se encuentra con la realidad tecnológica (MongoDB).
* **Para qué sirve:** Es el **Adaptador de Salida**. Aquí es donde vive la dependencia de Spring Data MongoDB.
* **Paso a paso:** 1. El `UserMongoAdapter` recibe el objeto `User` del dominio.
    2. Usa el `UserMapper` para convertir ese `User` en un `UserDocument` (el que tiene el `@Document`).
    3. Llama al `UserMongoRepository` (la interfaz de Spring que extiende `MongoRepository`) para guardarlo físicamente.


### Resumen del flujo de datos (El "Viaje")

1.  **Entrada:** `UserController` (Infra) recibe JSON $\rightarrow$ Convierte a DTO.
2.  **Mando:** Llama al Puerto `RegistrarUserUseCase` (Dominio).
3.  **Lógica:** `RegistrarUserUseCaseImpl` (Aplicación) procesa la lógica y crea el modelo `User`.
4.  **Salida:** Llama al Puerto `UserRepository` (Dominio).
5.  **Persistencia:** `UserMongoAdapter` (Infra) convierte `User` a `UserDocument` y lo guarda en **Mongo**.

### ¿Por qué tantas carpetas?

Si mañana decides que ya no quieres usar MongoDB y prefieres guardar en un archivo de texto o en una base de datos SQL: 
* **NO** tocas la carpeta `dominio`.
* **NO** tocas la carpeta `application`.
* **SOLO** creas una nueva carpeta en `infrastructure/out/persistence/sql` y creas un nuevo adaptador. El resto del sistema ni se entera del cambio.

