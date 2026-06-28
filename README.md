# Tennis Club Project (Backend)

## Descripción del proyecto

Este repositorio contiene el backend de **Tennis Club Project**, una aplicación web para la gestión de un club de tenis desarrollada como **proyecto académico en grupo para un cliente externo**.

El objetivo del proyecto fue simular un entorno real de desarrollo de software, trabajando mediante control de versiones, revisiones de código y desarrollo colaborativo. El resultado fue una versión **MVP funcional**, integrada con un frontend desarrollado de forma independiente.

Este repositorio recoge el trabajo realizado durante el desarrollo del backend y servirá como base para continuar incorporando mejoras y nuevas funcionalidades de forma personal tras la finalización del proyecto.

---

# Objetivo del sistema

La aplicación centraliza la gestión de un club de tenis mediante una API REST que permite administrar tanto la actividad diaria del club como la organización de competiciones.

Entre las funcionalidades implementadas destacan:

* Registro y autenticación de usuarios.
* Gestión de reservas de pistas mediante franjas horarias.
* Creación y administración de torneos.
* Inscripción de jugadores en competiciones.
* Gestión de usuarios con distintos roles (USER / ADMIN).
* Administración de pistas, reservas y torneos.

---

# Estado del proyecto

El proyecto se encuentra finalizado en su alcance académico, alcanzando una versión **MVP completamente funcional**.

Aunque cumple con los requisitos definidos durante el desarrollo, todavía existen múltiples posibilidades de ampliación y mejora que seguiré desarrollando sobre este repositorio como parte de mi aprendizaje personal.

---

# Mi participación

Este proyecto fue desarrollado de forma colaborativa junto a otros compañeros, por lo que el código mostrado no corresponde únicamente a mi trabajo.

Mi participación se centró principalmente en el desarrollo de funcionalidades del backend relacionadas con la gestión de reservas y torneos, la mejora de distintos endpoints de la API, la documentación del proyecto, la corrección de incidencias detectadas durante el desarrollo y la revisión de código mediante Pull Requests.

A partir de este punto, las nuevas funcionalidades y mejoras incorporadas a este repositorio serán desarrolladas de forma individual.

---

# Tecnologías utilizadas

## Backend

* Java 21
* Spring Boot
* Spring Web
* Spring Security
* Spring Data MongoDB
* MongoDB
* JWT
* Lombok
* MapStruct
* OpenAPI / Swagger

## Arquitectura

El backend sigue una **Arquitectura Hexagonal (Ports & Adapters)** con el objetivo de desacoplar la lógica de negocio de la infraestructura y facilitar el mantenimiento del sistema.

### Dominio

Contiene el núcleo de la aplicación:

* Entidades del negocio.
* Modelos del sistema.
* Reglas de dominio.

### Capa de Aplicación

Implementa los casos de uso de la aplicación mediante:

* Use Cases.
* Implementaciones de casos de uso.
* Ports In.
* Ports Out.

### Adaptadores de entrada

Responsables de exponer la API REST.

Incluyen:

* Controllers.
* DTOs.
* Validación de peticiones HTTP.

### Adaptadores de salida

Responsables del acceso a la persistencia.

Incluyen:

* Repositorios MongoDB.
* Implementaciones de los puertos de salida.

---

# Arquitectura Full-Stack

Este backend forma parte de una aplicación Full-Stack cuyo frontend fue desarrollado de manera independiente utilizando:

* React 18
* TypeScript
* Vite
* Tailwind CSS

La comunicación entre ambos sistemas se realiza mediante una API REST utilizando JSON y autenticación basada en JWT.

El backend es responsable de:

* Gestión de usuarios.
* Gestión de reservas.
* Gestión de torneos.
* Aplicación de la lógica de negocio.
* Control de permisos mediante roles.
* Exposición de la API consumida por el frontend.

---

# Cómo ejecutar el proyecto

## Requisitos

* Java 21
* Maven
* MongoDB

## Pasos

1. Clonar el repositorio.

2. Iniciar MongoDB.

3. Ejecutar la aplicación Spring Boot.

4. Acceder a la documentación de la API mediante Swagger:

```
http://localhost:8080/swagger-ui/index.html#/
```

MongoDB crea automáticamente las colecciones necesarias durante la ejecución del proyecto.

---

# Documentación de la API

Toda la API puede probarse desde Swagger.

Desde esta interfaz es posible:

* Crear usuarios.
* Autenticarse.
* Gestionar reservas.
* Administrar torneos.
* Consultar clasificaciones.
* Ejecutar el resto de operaciones disponibles en la aplicación.

---

# Mejoras futuras

Este repositorio continuará evolucionando con nuevas funcionalidades desarrolladas de forma individual. Algunas de las mejoras previstas son:

* Simulación automática de torneos y generación de resultados.
* Ampliación de la gestión de torneos.
* Incorporación de pruebas unitarias mediante JUnit y Mockito.
* Mejora de la documentación técnica.
* Refactorización y optimización de distintos casos de uso.
* Corrección de incidencias detectadas durante el desarrollo.
* Incorporación de nuevas funcionalidades para seguir utilizando el proyecto como práctica de desarrollo backend.

---

# Objetivos de la arquitectura

La utilización de Arquitectura Hexagonal permite:

* Separar claramente las responsabilidades del sistema.
* Desacoplar la lógica de negocio del framework y de la base de datos.
* Facilitar el mantenimiento y la escalabilidad del proyecto.
* Permitir la sustitución de componentes de infraestructura con un impacto mínimo sobre el dominio.
* Favorecer la evolución del proyecto mediante una organización modular del código.
