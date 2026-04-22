
## Cómo están conectados

```
RegistrarUserUseCaseImpl          GlobalExceptionHandler
        │                                  │
        │  throw new                       │  @ExceptionHandler
        │  UserAlreadyExistsException()    │  (UserAlreadyExistsException.class)
        │                                  │
        └──────────────────────────────────┘
              Spring intercepta automáticamente
```

## Paso a paso

**1.** En `RegistrarUserUseCaseImpl` lanzas la excepción:
```java
throw new UserAlreadyExistsException("Ya existe un usuario con el email: " + user.getEmail());
```

**2.** Esa excepción sube por la cadena de llamadas hasta llegar al controlador (`UserController`).

**3.** Spring ve que hay un `@RestControllerAdvice` — el `GlobalExceptionHandler` — y busca si tiene algún método anotado con `@ExceptionHandler` que coincida con el tipo de excepción.

**4.** Encuentra este método y lo ejecuta automáticamente:
```java
@ExceptionHandler(UserAlreadyExistsException.class)
public ResponseEntity<ErrorResponseDTO> handleUserAlreadyExists(...)
```

**5.** Devuelve el 409 al cliente.

## La clave

- `@RestControllerAdvice` → le dice a Spring *"vigila todas las excepciones de todos los controladores"*
- `@ExceptionHandler(X.class)` → le dice *"cuando ocurra una excepción de tipo X, ejecuta este método"*

**Nunca tienes que llamar al `GlobalExceptionHandler` manualmente** — Spring lo hace solo en cuanto detecta una excepción no capturada. ✅

- 1. Cliente llama a POST /api/user (Swagger)
   ↓
- 2. UserController recibe la petición
   ↓
- 3. RegistrarUserUseCaseImpl valida los datos
   ↓
- 4. Email duplicado → lanza UserAlreadyExistsException
   ↓
- 5. Spring detecta la excepción automáticamente
   ↓
- 6. GlobalExceptionHandler la captura
   ↓
- 7. Devuelve 409 al cliente