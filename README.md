# RNFC Monolito

Monolito Spring Boot que consolida los 10 microservicios del sistema RNFC (Registro Nacional de Fútbol Chileno) en una sola aplicación y una sola base de datos. El código de los microservicios originales se mantiene como referencia y no fue modificado.

## Stack

- Java 17 (compilado con `release 17`; funciona también con JDK 21/24)
- Spring Boot 3.5.14: Web, Data JPA, Validation, Security, OAuth2 Resource Server, Actuator
- MySQL (producción) / H2 (tests)
- JWT (jjwt 0.12.6), BCrypt
- SpringDoc / Swagger UI (`/swagger-ui.html`, `/v3/api-docs`)

## Estructura

Paquetes por dominio bajo `com.rnfc.monolito`:

| Paquete | Origen |
|---|---|
| `geo` | RNFC_geo-main (países, regiones, ciudades, nacionalidades) |
| `coach` | RNFC_coach-main (entrenadores) |
| `club` | RNFC_clubs-main (clubes, palmarés, movimiento de plantilla) |
| `jugador` | RNFC_jugador-main (jugadores, pie dominante, posición) |
| `partido` | RNFC_partido-main (partidos, incidencias, tipo de incidencia) |
| `competicion` | RNFC_competicion-main (competiciones, tipo de competición) |
| `usuario` | RNFC_usuario (usuarios, tipos de usuario, login JWT) |
| `agencia` | Agencia (agencias y contratos) |
| `clasificacionliga` | ClasificacionLiga |
| `estadisticajugador` | RNFC_EstadisticaJugador |
| `common.config` | `SecurityConfig` consolidado (antes en API Gateway + usuarios) |
| `common.exception` | `GlobalExceptionHandler` global |

Los servicios que antes se comunicaban por REST (`RestTemplate` a `localhost`) ahora se invocan directamente por inyección de dependencias. El API Gateway y Eureka no se portaron.

## Configuración

`src/main/resources/application.properties`:

```properties
server.port=8080
spring.datasource.url=jdbc:mysql://localhost:3306/rnfc_monolito_db?createDatabaseIfNotExist=true&useSSL=false&serverTimezone=America/Santiago
spring.datasource.username=root
spring.datasource.password=
spring.jpa.hibernate.ddl-auto=update
```

Los tests usan H2 en memoria en modo MySQL (`src/test/resources/application.properties`), por lo que no requieren base de datos.

## Ejecución

```powershell
# Compilar
.\mvnw.cmd -DskipTests compile

# Tests (215 pruebas)
.\mvnw.cmd test

# Levantar
.\mvnw.cmd spring-boot:run
```

## Rutas principales

Base URL: `http://localhost:8080/api`

Públicas (sin token):

- `/paises`, `/regiones`, `/ciudades`, `/nacionalidades`
- `/entrenadores`, `/clubs`, `/palmares`, `/movimiento_plantilla`
- `/jugadores`, `/piedominante`, `/posicion`
- `/partidos`, `/incidencias`, `/tipoincidencia`
- `/competiciones`, `/tipocompeticion`
- `/usuarios/login` (POST), `/usuarios` (POST), `/usuariotipo`

Requieren JWT válido:

- `/agencias`, `/contratos`
- `/clasificacionliga`
- `/estadisticas-jugador`

Todas las rutas de los controladores llevan el prefijo `/api`. Swagger UI (`/swagger-ui.html`), OpenAPI (`/v3/api-docs`) y Actuator (`/actuator`) quedan fuera del prefijo, en la raíz.

Rutas conservadas tal cual de los microservicios originales (por ejemplo `/clubs`, no `/clubes`; `/estadisticas-jugador` en singular).

## Seguridad

- `SecurityConfig` unifica las reglas del API Gateway y del microservicio de usuarios.
- El claim `roles` del JWT se convierte directamente a autoridades (sin prefijo).
- Contraseñas con BCrypt; `UsuarioDetailsService` autentica contra la tabla de usuarios.
- `GlobalExceptionHandler` responde 400 (validación), 404 (`IllegalArgumentException`), 403 (`AccessDeniedException`) y 500.

## Hallazgos conservados

Se preservaron comportamientos originales para no alterar la lógica, aunque son defectos conocidos:

- `RegionService.EliminarRegion` elimina de `paisesRepository` en lugar de `regionesRepository` (bug del microservicio geo).
- `ClasificacionLigaController` usa `hasAuthority('ROL_SOPORTE','ROL_ADM')` con dos argumentos, lo que en Spring Security lanza error si se evalúa; pendiente de corregir.
- Algunos mensajes de error originales no distinguen "no existe" de "ya existe" (p. ej. actualización de entrenador/club); se normalizaron solo los usados por los tests.

## Tests

- 23 clases, 215 pruebas: unitarias de servicios con Mockito y un `contextLoads` con `@SpringBootTest`.
- Los tests que antes mockeaban `RestTemplate` fueron reescritos para mockear los servicios locales (`PaisService`, `CiudadService`, `ClubService`, `JugadorService`, `CompeticionService`, `NacionalidadService`).
