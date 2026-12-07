# Sistema de gestión de atenciones médicas

Backend desarrollado con Java 25 y Spring Boot 4.0.10 para el Laboratorio N° 14 de Construcción y Evolución de Software (IS-388) en la UNSCH.

La API administra atenciones médicas, personas, pacientes, médicos y especialidades sobre una base de datos H2 en memoria (con script SQL de referencia en `database/init.sql`). El acceso está protegido con Spring Security y tokens JWT para los roles `ADMIN`, `MEDICO` y `PACIENTE`.

## Requisitos

- JDK 25 instalado (el proyecto incluye Maven Wrapper, así que no hace falta instalar Maven).

## Cómo ejecutarlo

En Windows (PowerShell):

```powershell
.\mvnw.cmd spring-boot:run
```

En Linux o macOS:

```bash
./mvnw spring-boot:run
```

El servidor levanta en `http://localhost:8080`. Al iniciar, `DataInitializer` carga datos de prueba automáticamente.

Para correr las pruebas de integración:

```powershell
.\mvnw.cmd test
```

## Usuarios de prueba

| Usuario | Contraseña | Rol |
| :--- | :--- | :--- |
| `admin` | `Admin123*` | `ADMIN` |
| `medico1` | `Medico123*` | `MEDICO` |
| `medico2` | `Medico123*` | `MEDICO` |
| `paciente1` | `Paciente123*` | `PACIENTE` |
| `paciente2` | `Paciente123*` | `PACIENTE` |

## Endpoints

| Método | Ruta | Rol | Descripción |
| :--- | :--- | :--- | :--- |
| `POST` | `/api/auth/login` | Público | Inicia sesión y devuelve el token JWT |
| `GET` | `/api/atenciones` | `ADMIN` | Lista las atenciones con paginación |
| `GET` | `/api/atenciones/mias` | `PACIENTE` | Lista las atenciones del paciente autenticado |
| `GET` | `/api/atenciones/buscar` | `ADMIN`, `MEDICO` | Filtra por médico, fechas o estado (`@Query`) |
| `POST` | `/api/atenciones` | `ADMIN`, `MEDICO` | Registra una nueva atención |
| `PUT` | `/api/atenciones/{id}` | `ADMIN`, `MEDICO` | Actualiza una atención existente |
| `DELETE` | `/api/atenciones/{id}` | `ADMIN` | Elimina una atención |

## Pruebas en Postman

La colección lista para importar está en `postman/Atenciones_Medicas_Lab14.postman_collection.json`. Al ejecutar los endpoints de login, los tokens se guardan automáticamente en las variables de la colección.
