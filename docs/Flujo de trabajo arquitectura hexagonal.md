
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

