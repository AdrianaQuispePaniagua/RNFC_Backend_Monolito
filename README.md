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

# Tests (264 pruebas)
.\mvnw.cmd test

# Levantar
.\mvnw.cmd spring-boot:run
```

## Rutas principales

Base URL: `http://localhost:8080/api`

Públicas (sin token):

- `/paises`, `/regiones`, `/ciudades`, `/nacionalidades`
- `/entrenadores`, `/clubs`, `/palmares`, `/movimiento_plantilla`
- `/jugadores` (GET), `/piedominante`, `/posicion`
- `/jugadores/{id}/perfil` (GET): foto con autor y licencia, resumen, fuente y trayectoria
- `/partidos`, `/incidencias`, `/tipoincidencia`
- `/competiciones`, `/tipocompeticion`
- `/clasificacionliga` (solo GET; crear, editar y borrar requiere `ROL_SOPORTE` o `ROL_ADM`)
- `/usuarios/login` (POST; 401 si las credenciales no calzan), `/usuarios` (POST, registro), `/usuariotipo` (GET)
- `/espn/**` (solo GET): reenvía al servidor las consultas de fútbol a la API pública de ESPN (`/espn/site/v2/sports/soccer/...` y `/espn/v2/sports/soccer/...`), para que el frontend en producción no dependa de las cabeceras CORS de ESPN

Requieren JWT válido:

- `/agencias`, `/contratos`
- `/estadisticas-jugador`

Usuarios (el frontend usa estas rutas para el login y las cuentas; ya no usa json-server):

| Ruta | Quién | Qué hace |
|---|---|---|
| `POST /usuarios` | Cualquiera | Registro. Sin sesión de administrador la cuenta queda como USUARIO COMUN aunque el cuerpo pida otro tipo. 409 si el correo existe, 400 si la contraseña tiene menos de 8 caracteres |
| `GET /usuarios/me` | Con sesión | Los datos de quien inició sesión |
| `GET /usuarios`, `GET /usuarios/{id}` | `ROL_ADM` | Listar y ver cuentas |
| `PUT /usuarios/{id}` | Dueño o `ROL_ADM` | Edita nombres, correo y contraseña; solo el administrador cambia el tipo. Responde `{usuario, token}`: si se editó la propia cuenta trae un token nuevo. Si cambia el correo, sus jugadores (`emailCreador`) pasan al nuevo |
| `DELETE /usuarios/{id}` | `ROL_ADM` | Borra una cuenta (no la propia) |
| `POST/PUT/DELETE /usuariotipo` | `ROL_ADM` | Del nombre del tipo sale el rol del token, por eso solo el administrador los cambia |

El token dura 8 horas (`jwt.duracion-segundos`, variable `JWT_DURACION_SEGUNDOS`).

Jugadores (requieren `ROL_GESTOR` o `ROL_ADM`; un gestor solo puede cambiar los jugadores que creó, el administrador cualquiera):

| Ruta | Qué hace |
|---|---|
| `POST /jugadores` | Crea un jugador; queda a nombre de quien inició sesión (`emailCreador`). El dorsal va de 1 a 99 y es único en el club: si otro jugador del club lo tiene, ese queda sin dorsal |
| `GET /jugadores/mios` | Los jugadores creados por quien inició sesión |
| `PUT /jugadores/{id}` | Edita la ficha; no cambia `emailCreador`, `fechaRegistro` ni `codigo`. Misma regla del dorsal que al crear |
| `DELETE /jugadores/{id}` | Borra el jugador junto con su perfil y trayectoria |
| `PUT /jugadores/{id}/perfil` | Crea o reemplaza el perfil (nombre completo, apodo, lugar de nacimiento, peso, posición detallada, debut, goles en clubes, resumen, foto con autor y licencia) y la trayectoria |

Todas las rutas de los controladores llevan el prefijo `/api`. Swagger UI (`/swagger-ui.html`), OpenAPI (`/v3/api-docs`) y Actuator (`/actuator`) quedan fuera del prefijo, en la raíz.

Rutas conservadas tal cual de los microservicios originales (por ejemplo `/clubs`, no `/clubes`; `/estadisticas-jugador` en singular).

## Seeders

`common.seed.SeedersService` reúne los seeders de la base:

- **Cuentas de prueba** (`cargarUsuarios`): las tres que muestra el panel de login del frontend, una por rol. `DataSeeder` las carga en cada arranque: crea las que falten y no toca las que ya existen, para no pisar una contraseña cambiada desde la app.

  | Email | Contraseña | Tipo de usuario | Rol en el token |
  |---|---|---|---|
  | `admin@rnfc.cl` | `admin123` | ADMINISTRADOR | `ROL_ADM` |
  | `gestor@rnfc.cl` | `gestor123` | GESTOR DEPORTIVO | `ROL_GESTOR` |
  | `usuario@rnfc.cl` | `usuario123` | USUARIO COMUN | `ROL_USUARIO` |

- **Datos de Wikipedia** (`cargar`): ver la sección siguiente.

`DataSeeder` además crea datos mínimos de prueba (país, nacionalidad, pies, posiciones, un club y dos jugadores) cuando faltan.

## Seed con datos de Wikipedia

`common.seed.WikipediaSeeder` (con `SeedersService.cargar`) carga en la base las 7 competiciones del fútbol chileno (Liga de Primera, Liga de Ascenso, Liga Femenina, Liga de Segunda, Copa Chile, Supercopa de Chile y Copa de la Liga) y los perfiles de los jugadores, a partir de dos JSON en `src/main/resources/seed/`:

| Archivo | Contenido |
|---|---|
| `ligas.json` | Competiciones, clubes (con entrenador y estadio), tablas, partidos, goleadores y campeón de cada liga |
| `perfiles-jugadores.json` | Un perfil por jugador: ficha, posición, dorsal, club, foto, resumen y trayectoria |

**Activarlo.** Está apagado por defecto (`rnfc.seed.wikipedia.enabled=false`), así no corre en los tests ni en cada reinicio. Para cargar los datos se arranca una vez con la variable de entorno:

```powershell
$env:RNFC_SEED_WIKIPEDIA_ENABLED = "true"; .\mvnw.cmd spring-boot:run
```

**Reiniciar.** Con `RNFC_SEED_WIKIPEDIA_REINICIAR=true` (además de `RNFC_SEED_WIKIPEDIA_ENABLED=true`) primero borra competiciones, clubes, entrenadores, jugadores y todo lo que depende de ellos (perfiles, trayectorias, estadísticas, partidos, incidencias, tablas, palmarés y movimientos de plantilla), incluidos los registros creados a mano y los de prueba de `DataSeeder`. Usuarios, países, posiciones y pies no se tocan, y tampoco `contrato`, que guarda ids de jugador y club sin clave foránea. El borrado y la carga van en una sola transacción: si la carga falla, no queda nada borrado.

Sin reiniciar, se puede volver a correr sin duplicar: cada fila se busca por su clave estable (`codigo` del club y del jugador, nombre y temporada de la competición, clubes y fecha del partido) y se actualiza. Los registros creados a mano (sin `codigo`) no se tocan.

**Base creada con una versión anterior.** `ddl-auto=update` agrega las columnas y tablas nuevas, pero no cambia las que ya existen. Si `rnfc_monolito_db` se creó antes de este cambio, `partido.jornada` sigue siendo obligatoria y el seed falla con los partidos de fase final. Hay que liberarla una vez antes de cargar:

```sql
ALTER TABLE partido MODIFY jornada INT NULL;
```

En una base nueva (por ejemplo la de AWS) no hace falta.

**Qué carga** (temporada 2026): 7 competiciones, 59 clubes con su entrenador, 1.788 jugadores con perfil y trayectoria, 646 partidos, 121 filas de tablas, los goleadores (en `estadistica_jugador`) y 5 campeones (en `palmares`).

**Qué no carga:**

- Partidos sin fecha o sin marcador (fases de grupos de Copa Chile y Copa de la Liga, y partidos por jugar), porque `partido` exige fecha y marcador. Las tablas de grupo sí se cargan.
- Fases eliminatorias que Wikipedia muestra como cuadro de llaves (Copa Chile, Copa de la Liga).
- Ciudad de los clubes (`id_ciudad = 0`) y país de los entrenadores (`id_pais = 0`): la fuente no los trae. Para editar uno de esos clubes por la API hay que asignarle una ciudad válida.
- Pie dominante: Wikipedia casi nunca lo informa; esos jugadores quedan con "No informado".

**Regenerar los JSON.** Salen de los scripts de scraping del frontend (`RNFC_react/scripts/scraping`). Desde esa carpeta:

```powershell
npm run scraping:ligas -- --salida ..\RNFC_Backend_Monolito\src\main\resources\seed
npm run scraping:perfiles -- --salida ..\RNFC_Backend_Monolito\src\main\resources\seed
```

**Licencia.** Los datos y textos vienen de Wikipedia (CC BY-SA 4.0): al mostrarlos hay que citar la fuente (`perfil_jugador.wikipedia_url`, `fuente`, `licencia`). Cada foto tiene su propio autor y licencia (`foto_autor`, `foto_licencia`, `foto_url_licencia`, `foto_pagina`), que hay que mostrar junto a la imagen.

**Cambios de esquema** que agregó el seed (columnas que aceptan nulo; `ddl-auto=update` las crea sin tocar los datos existentes):

| Tabla | Cambio |
|---|---|
| `jugador` | `codigo` (único), `dorsal` |
| `perfil_jugador` | Nueva, 1 a 1 con `jugador` (la llena el seed o el gestor con `PUT /jugadores/{id}/perfil`): nombre completo, apodo, lugar de nacimiento, peso, posición detallada, debut, goles en clubes, resumen, foto (URL, miniatura, autor, licencia, página) y fuente |
| `trayectoria_jugador` | Nueva: club, año desde/hasta, si es el actual y si fue préstamo |
| `club` | `codigo` (único) |
| `partido` | `fase`, `estadio`, `penales_local`, `penales_visitante`; `jornada` pasa a ser opcional (los partidos de fase final no tienen) |
| `clasificacion_liga` | `grupo` ("Zona Norte", "Grupo A"...), null si la competición tiene una sola tabla |
| `estadistica_jugador` | `id_competicion`, `temporada` |

## Despliegue con Docker (AWS EC2)

Archivos: `Dockerfile` (compila con Maven y corre el jar con Java 17 y un usuario sin privilegios), `docker-compose.prod.yml` (MySQL 8.4 + API) y `.env.prod.example` (plantilla de secretos).

### Variables de entorno

Todas tienen un valor por defecto para desarrollo local, así que `mvn spring-boot:run` funciona sin definir ninguna.

| Variable | Por defecto (local) | Producción |
|---|---|---|
| `SERVER_PORT` | `8091` | `8080` (publicado en el 80) |
| `DB_HOST`, `DB_PORT`, `DB_NAME` | `localhost`, `3306`, `rnfc_monolito_db` | `mysql`, `3306`, `rnfc_monolito_db` |
| `DB_USER`, `DB_PASSWORD` | `root`, vacía | Usuario y contraseña propios |
| `DB_PARAMS` | `createDatabaseIfNotExist=true&useSSL=false&serverTimezone=America/Santiago` | `useSSL=false&allowPublicKeyRetrieval=true&serverTimezone=America/Santiago` |
| `JWT_SECRET` | Clave de desarrollo | Clave nueva, mínimo 32 caracteres |
| `CORS_ORIGINS` | `http://localhost:5173` | URL exacta del sitio en S3, sin `/` final (varias separadas por coma) |
| `SWAGGER_ENABLED` | `true` | `false` (Swagger y `/v3/api-docs` responden 404) |
| `RNFC_SEED_WIKIPEDIA_ENABLED` | `false` | `true` solo en el primer arranque |

### Ensayo local

Con Docker Desktop corriendo:

```powershell
Copy-Item .env.prod.example .env.prod   # completar; CORS_ORIGINS=http://localhost:5173
docker compose -f docker-compose.prod.yml --env-file .env.prod up -d --build
docker compose -f docker-compose.prod.yml logs -f api   # hasta "Started RnfcMonolitoApplication"
curl.exe http://localhost/api/competiciones
docker compose -f docker-compose.prod.yml down
```

### En la EC2

```bash
git clone https://github.com/AdrianaQuispePaniagua/RNFC_Backend_Monolito.git
cd RNFC_Backend_Monolito
cp .env.prod.example .env.prod
nano .env.prod            # valores nuevos; RNFC_SEED_WIKIPEDIA_ENABLED=true la primera vez
chmod 600 .env.prod
docker build -t rnfc-api .
docker compose -f docker-compose.prod.yml --env-file .env.prod up -d
docker compose -f docker-compose.prod.yml logs -f api
curl http://localhost/api/competiciones
```

Cuando el seed termine, poner `RNFC_SEED_WIKIPEDIA_ENABLED=false` en `.env.prod` y volver a ejecutar `docker compose ... up -d`. Los contenedores se levantan solos si la EC2 se reinicia (`restart: unless-stopped`).

Comprobaciones desde fuera (deben fallar):

```powershell
curl.exe -i http://IP_ELASTICA/api/usuarios        # 401
curl.exe -I http://IP_ELASTICA/swagger-ui.html     # 404
Test-NetConnection IP_ELASTICA -Port 3306          # TcpTestSucceeded : False
```

## Seguridad

- `SecurityConfig` unifica las reglas del API Gateway y del microservicio de usuarios.
- El claim `roles` del JWT se convierte directamente a autoridades (sin prefijo).
- Contraseñas con BCrypt; `UsuarioDetailsService` autentica contra la tabla de usuarios.
- `GlobalExceptionHandler` responde 400 (validación), 401 (credenciales incorrectas), 404 (`IllegalArgumentException`), 403 (`AccessDeniedException`), el código de cada `ResponseStatusException` (ej. 409 correo repetido) y 500.

## Hallazgos conservados

Se preservaron comportamientos originales para no alterar la lógica, aunque son defectos conocidos:

- `RegionService.EliminarRegion` elimina de `paisesRepository` en lugar de `regionesRepository` (bug del microservicio geo).
- `ClasificacionLigaController` usa `hasAuthority('ROL_SOPORTE','ROL_ADM')` con dos argumentos, lo que en Spring Security lanza error si se evalúa; pendiente de corregir.
- Algunos mensajes de error originales no distinguen "no existe" de "ya existe" (p. ej. actualización de entrenador/club); se normalizaron solo los usados por los tests.

## Tests

- 30 clases, 264 pruebas: unitarias de servicios con Mockito, un `contextLoads` con `@SpringBootTest` y pruebas de integración en H2 (login, seguridad, seeders y panel del gestor).
- `SeedersServiceTest` carga los JSON reales de `seed/` dos veces para comprobar qué inserta y que no duplica, y que las cuentas de prueba inician sesión con su rol.
- `UsuarioCuentasIntegrationTest` recorre las cuentas: registro, login, `/me`, edición, borrado y quién puede cada cosa.
- `JugadorGestorIntegrationTest` recorre el panel del gestor: crear un jugador con perfil y trayectoria, y quién puede cambiarlo.
- Los tests que antes mockeaban `RestTemplate` fueron reescritos para mockear los servicios locales (`PaisService`, `CiudadService`, `ClubService`, `JugadorService`, `CompeticionService`, `NacionalidadService`).
