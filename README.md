Este proyecto es una aplicación web para la gestión de un club de tenis que permite a los usuarios registrarse, reservar pistas en franjas horarias y participar en torneos de distintos tipos, incluyendo ligas y torneos eliminatorios.
La plataforma está diseñada para dos roles principales: usuarios (socios) y administradores, cada uno con funcionalidades específicas dentro del sistema.
Se trata de un proyecto académico desarrollado en grupo con el objetivo de simular un entorno real de desarrollo de software. El sistema ha sido validado mediante demos funcionales en su versión MVP junto con la integración del frontend.

OBJETIVO DEL SISTEMA:
El sistema busca centralizar la gestión de un club de tenis, permitiendo:
- Registro y autenticación de usuarios
- Reserva de pistas por franjas horarias fijas (por ejemplo, 11:00–12:00)
- Inscripción y gestión de torneos
- Administración de pistas, usuarios y competiciones
- Control de roles (USER / ADMIN) para acceso a funcionalidades diferenciadas

ESTADO DEL PROYECTO:
El proyecto se encuentra en una fase MVP funcional. El backend implementa las principales funcionalidades requeridas, aunque el sistema aún está en desarrollo y presenta margen de mejora y ampliación de características.

ARQUITECTURA DEL SISTEMA (HEXAGONAL):
El backend está diseñado siguiendo una arquitectura hexagonal (Ports & Adapters), con el objetivo de desacoplar la lógica de negocio de la infraestructura y las dependencias externas.

ESTRUCTURA GENERAL:
1.- DOMINIO:
  Contiene el núcleo del sistema:
   - Entidades del negocio
   - Reglas de dominio
   - Modelos principales del sistema

2.- CAPA DE APLICACIÓN (Application Layer):
  Gestiona la lógica de negocio y los casos de uso del sistema:
   - usecase: definición de las operaciones disponibles
   - usecaseImpl: implementación de los casos de uso
   - ports.in: definición de la entrada al sistema (casos de uso expuestos)
   - ports.out: definición de las dependencias hacia infraestructura externa

3.- ADAPTADORES DE ENTRADA (Inbound adapters):
  Responsables de exponer la aplicación al exterior mediante API REST:
   - Controllers (Spring Boot)
   - DTOs de entrada y salida
   - Validación de requests HTTP

4.- ADAPTADORES DE SALIDA (Outbound adapters):
  Responsables de acceso a la persistencia y sistemas externos:
   - Repositorios basados en Spring Data MongoDB
   - Interfaces que extienden MongoRepository
   - Implementaciones de ports.out

INFRAESTRUCTURA:
- Spring Boot como framework principal
- Spring Web para exponer la API REST
- Spring Data MongoDB para persistencia
- MongoDB como base de datos NoSQL
- DTOs para desacoplar API y dominio

VISIÓN DEL SISTEMA (FULL-STACK):
Este backend forma parte de una aplicación full-stack junto con un frontend independiente desarrollado en React.

El frontend actúa como cliente de la API REST del backend, consumiendo sus endpoints para todas las funcionalidades del sistema.

La comunicación entre ambos sistemas se realiza mediante HTTP utilizando JSON como formato de intercambio de datos, y la autenticación se basa en JWT con control de roles.

Responsabilidades del backend:
- Gestión de usuarios, reservas y torneos
- Aplicación de la lógica de negocio
- Control de permisos mediante roles (USER / ADMIN)
- Exposición de la API REST consumida por el frontend

FRONTEND (CLIENTE DEL SISTEMA):
El frontend es una aplicación independiente desarrollada con React 18, TypeScript, Vite y Tailwind CSS.

Este se encarga de la interfaz de usuario y del consumo de la API del backend para todas las operaciones del sistema.

Las principales funcionalidades del frontend incluyen:
- Autenticación de usuarios mediante JWT
- Gestión de reservas de pistas
- Inscripción y seguimiento de torneos
- Panel de administración para usuarios con rol ADMIN

El sistema ha sido probado mediante demos funcionales en su versión MVP, funcionando de forma integrada con el backend en un entorno de pruebas.

OBJETIVO DE LA ARQUITECTURA:
Esta arquitectura permite:
- Separación clara de responsabilidades
- Independencia del framework en la lógica de negocio
- Mayor facilidad de mantenimiento y escalabilidad
- Posibilidad de cambiar infraestructura sin afectar el dominio
- Testabilidad más sencilla de los casos de uso
