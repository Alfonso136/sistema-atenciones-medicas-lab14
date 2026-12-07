# Sistema de Gestión de Atenciones Médicas (Backend)

API REST desarrollada con **Java 25** y **Spring Boot 4.0.10** para el Laboratorio N° 14 del curso *Construcción y Evolución de Software (IS-388)* de la Universidad Nacional San Cristóbal de Huamanga (UNSCH).

## Arquitectura

El proyecto sigue una separación por capas bajo el patrón MVC para servicios REST:

- `model`: entidades JPA (`Persona`, `Usuario`, `Paciente`, `Empleado`, `Especialidad`, `Atencion`) y enumeraciones (`Rol`, `EstadoAtencion`), incluyendo la relación N:M `medico_especialidad`.
- `repository`: repositorios de Spring Data JPA, paginación y consulta JPQL personalizada con `@Query` (`buscarPorFiltros`).
- `dto`: registros inmutables (`record`) con anotaciones de Bean Validation (`@NotNull`, `@NotBlank`, `@Size`, `@Positive`).
- `service`: lógica de negocio desacoplada y validaciones de reglas de dominio.
- `controller`: exposición de endpoints REST y respuestas HTTP estandarizadas.
- `security`: autenticación *stateless* con Spring Security y tokens JWT firmados con HMAC-SHA256 (`jjwt 0.12.6`).
- `exception`: manejo centralizado de errores con `@RestControllerAdvice`.

## Requisitos previos

- **JDK 25** (OpenJDK 25 o superior).
- No requiere instalación global de Maven; el repositorio incluye Maven Wrapper (`mvnw` / `mvnw.cmd`).

## Ejecución local

En Windows (PowerShell):

```powershell
$env:JAVA_HOME = "C:\Users\Lenovo\.jdks\openjdk-25"
.\mvnw.cmd spring-boot:run
```

En Linux / macOS:

```bash
./mvnw spring-boot:run
```

La aplicación inicia en `http://localhost:8080`. La base de datos H2 se inicializa automáticamente al arrancar con `DataInitializer` y también se incluye el esquema SQL de referencia en `database/init.sql`.

## Pruebas automatizadas

```powershell
.\mvnw.cmd test
```

## Credenciales de prueba precargadas

| Usuario | Contraseña | Rol |
| :--- | :--- | :--- |
| `admin` | `Admin123*` | `ADMIN` |
| `medico1` | `Medico123*` | `MEDICO` |
| `medico2` | `Medico123*` | `MEDICO` |
| `paciente1` | `Paciente123*` | `PACIENTE` |
| `paciente2` | `Paciente123*` | `PACIENTE` |

## Endpoints principales

| Método | Ruta | Roles permitidos | Descripción |
| :--- | :--- | :--- | :--- |
| `POST` | `/api/auth/login` | Público | Autentica credenciales y retorna un JWT |
| `GET` | `/api/atenciones` | `ADMIN` | Lista todas las atenciones con paginación y ordenamiento |
| `GET` | `/api/atenciones/mias` | `PACIENTE` | Lista las atenciones del paciente autenticado |
| `GET` | `/api/atenciones/buscar` | `ADMIN`, `MEDICO` | Consulta `@Query` por médico, rango de fechas y estado |
| `POST` | `/api/atenciones` | `ADMIN`, `MEDICO` | Registra una nueva atención médica |
| `PUT` | `/api/atenciones/{id}` | `ADMIN`, `MEDICO` | Actualiza fecha, motivo, médico o estado |
| `DELETE` | `/api/atenciones/{id}` | `ADMIN` | Elimina una atención por identificador |

## Colección de Postman

Importe `postman/Atenciones_Medicas_Lab14.postman_collection.json` en Postman. Los requests de login almacenan automáticamente los tokens JWT en variables de colección (`adminToken`, `medicoToken`, `pacienteToken`).
