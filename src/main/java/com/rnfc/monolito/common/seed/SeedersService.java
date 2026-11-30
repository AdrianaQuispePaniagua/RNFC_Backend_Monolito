package com.rnfc.monolito.common.seed;

import java.io.IOException;
import java.io.InputStream;
import java.text.Normalizer;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Objects;
import java.util.function.Function;
import java.util.stream.Collectors;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.core.io.Resource;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.rnfc.monolito.clasificacionliga.model.ClasificacionLiga;
import com.rnfc.monolito.clasificacionliga.repository.ClasificacionLigaRepository;
import com.rnfc.monolito.club.model.Club;
import com.rnfc.monolito.club.model.Palmares;
import com.rnfc.monolito.club.repository.ClubRepository;
import com.rnfc.monolito.club.repository.MovimientoPlantillaRepository;
import com.rnfc.monolito.club.repository.PalmaresRepository;
import com.rnfc.monolito.coach.model.Entrenador;
import com.rnfc.monolito.coach.repository.EntrenadorRepository;
import com.rnfc.monolito.common.seed.DatosSeedWikipedia.ArchivoLigas;
import com.rnfc.monolito.common.seed.DatosSeedWikipedia.ArchivoPerfiles;
import com.rnfc.monolito.common.seed.DatosSeedWikipedia.ClubLiga;
import com.rnfc.monolito.common.seed.DatosSeedWikipedia.Foto;
import com.rnfc.monolito.common.seed.DatosSeedWikipedia.GoleadorLiga;
import com.rnfc.monolito.common.seed.DatosSeedWikipedia.Liga;
import com.rnfc.monolito.common.seed.DatosSeedWikipedia.PartidoLiga;
import com.rnfc.monolito.common.seed.DatosSeedWikipedia.PasoTrayectoria;
import com.rnfc.monolito.common.seed.DatosSeedWikipedia.Perfil;
import com.rnfc.monolito.common.seed.DatosSeedWikipedia.PosicionLiga;
import com.rnfc.monolito.competicion.model.Competicion;
import com.rnfc.monolito.competicion.model.TipoCompeticion;
import com.rnfc.monolito.competicion.repository.CompeticionRepository;
import com.rnfc.monolito.competicion.repository.TipoCompeticionRepository;
import com.rnfc.monolito.estadisticajugador.model.EstadisticaJugador;
import com.rnfc.monolito.estadisticajugador.repository.EstadisticaJugadorRepository;
import com.rnfc.monolito.geo.model.Nacionalidad;
import com.rnfc.monolito.geo.model.Pais;
import com.rnfc.monolito.geo.repository.NacionalidadRepository;
import com.rnfc.monolito.geo.repository.PaisRepository;
import com.rnfc.monolito.jugador.model.Jugador;
import com.rnfc.monolito.jugador.model.PerfilJugador;
import com.rnfc.monolito.jugador.model.PieDominante;
import com.rnfc.monolito.jugador.model.PosicionJugador;
import com.rnfc.monolito.jugador.model.TrayectoriaJugador;
import com.rnfc.monolito.jugador.repository.JugadorRepository;
import com.rnfc.monolito.jugador.repository.PerfilJugadorRepository;
import com.rnfc.monolito.jugador.repository.PieRepository;
import com.rnfc.monolito.jugador.repository.PosicionRepository;
import com.rnfc.monolito.jugador.repository.TrayectoriaJugadorRepository;
import com.rnfc.monolito.partido.model.Partido;
import com.rnfc.monolito.partido.repository.IncidenciaRepository;
import com.rnfc.monolito.partido.repository.PartidoRepository;
import com.rnfc.monolito.usuario.model.TipoUsuario;
import com.rnfc.monolito.usuario.model.Usuario;
import com.rnfc.monolito.usuario.repository.TipoUsuarioRepository;
import com.rnfc.monolito.usuario.repository.UsuarioRepository;

/**
 * Seeders de la base:
 * <ul>
 * <li>{@link #cargarUsuarios()}: las cuentas de prueba del panel de login del frontend (una por
 * rol). Corre siempre, desde DataSeeder.</li>
 * <li>{@link #cargar}: los datos obtenidos por scraping de Wikipedia: competiciones, clubes,
 * entrenadores, jugadores con perfil y trayectoria, partidos, tablas, goleadores y campeones.
 * Corre solo si está activado (ver WikipediaSeeder).</li>
 * </ul>
 *
 * Los dos se pueden repetir sin duplicar. Datos de Wikipedia: cada fila se busca por su clave estable (codigo del club y del
 * jugador, nombre y temporada de la competición, clubes y fecha del partido...) y se actualiza.
 * Los registros creados a mano (sin codigo) no se modifican.
 *
 * Antes de cargar se lee cada tabla una sola vez y se trabaja en memoria: así no se hace una
 * consulta por cada uno de los ~2.000 jugadores.
 */
@Service
public class SeedersService {

    private static final Logger log = LoggerFactory.getLogger(SeedersService.class);

    static final String EMAIL_CREADOR = "admin@rnfc.cl";
    static final String PIE_NO_INFORMADO = "No informado";
    static final String POSICION_NO_INFORMADA = "No informada";

    /** Cuenta de prueba: la misma que muestra el panel de login del frontend. */
    public record CuentaPrueba(
            String email,
            String password,
            String tipoUsuario,
            String primerNombre,
            String segundoNombre,
            String primerApellido,
            String segundoApellido) {
    }

    // Una por rol. El rol del token sale del nombre del tipo de usuario (ver JwtService)
    public static final List<CuentaPrueba> CUENTAS_PRUEBA = List.of(
            new CuentaPrueba("admin@rnfc.cl", "admin123", "ADMINISTRADOR",
                    "Administrador", null, "RNFC", null),
            new CuentaPrueba("gestor@rnfc.cl", "gestor123", "GESTOR DEPORTIVO",
                    "Camila", "Andrea", "Rojas", "Muñoz"),
            new CuentaPrueba("usuario@rnfc.cl", "usuario123", "USUARIO COMUN",
                    "Diego", null, "Soto", "Pérez"));

    // País -> nacionalidad (gentilicio) para los países que aparecen en los planteles
    private static final Map<String, String> GENTILICIOS = Map.ofEntries(
            Map.entry("chile", "Chilena"), Map.entry("argentina", "Argentina"),
            Map.entry("uruguay", "Uruguaya"), Map.entry("paraguay", "Paraguaya"),
            Map.entry("colombia", "Colombiana"), Map.entry("venezuela", "Venezolana"),
            Map.entry("peru", "Peruana"), Map.entry("bolivia", "Boliviana"),
            Map.entry("ecuador", "Ecuatoriana"), Map.entry("brasil", "Brasileña"),
            Map.entry("estados unidos", "Estadounidense"), Map.entry("espana", "Española"),
            Map.entry("italia", "Italiana"), Map.entry("grecia", "Griega"),
            Map.entry("francia", "Francesa"), Map.entry("alemania", "Alemana"),
            Map.entry("mexico", "Mexicana"), Map.entry("panama", "Panameña"),
            Map.entry("costa rica", "Costarricense"), Map.entry("haiti", "Haitiana"),
            Map.entry("japon", "Japonesa"), Map.entry("cuba", "Cubana"),
            Map.entry("canada", "Canadiense"), Map.entry("palestina", "Palestina"),
            Map.entry("siria", "Siria"), Map.entry("cabo verde", "Caboverdiana"),
            Map.entry("camerun", "Camerunesa"));

    public record Resumen(
            int competiciones,
            int clubes,
            int jugadores,
            int perfiles,
            int pasosTrayectoria,
            int partidos,
            int partidosOmitidos,
            int filasTabla,
            int goleadores,
            int campeones,
            int jugadoresOmitidos) {
    }

    private final ObjectMapper objectMapper;
    private final CompeticionRepository competicionRepository;
    private final TipoCompeticionRepository tipoCompeticionRepository;
    private final ClubRepository clubRepository;
    private final EntrenadorRepository entrenadorRepository;
    private final PaisRepository paisRepository;
    private final NacionalidadRepository nacionalidadRepository;
    private final PieRepository pieRepository;
    private final PosicionRepository posicionRepository;
    private final JugadorRepository jugadorRepository;
    private final PerfilJugadorRepository perfilJugadorRepository;
    private final TrayectoriaJugadorRepository trayectoriaJugadorRepository;
    private final PartidoRepository partidoRepository;
    private final ClasificacionLigaRepository clasificacionLigaRepository;
    private final EstadisticaJugadorRepository estadisticaJugadorRepository;
    private final PalmaresRepository palmaresRepository;
    private final IncidenciaRepository incidenciaRepository;
    private final MovimientoPlantillaRepository movimientoPlantillaRepository;
    private final TipoUsuarioRepository tipoUsuarioRepository;
    private final UsuarioRepository usuarioRepository;
    private final PasswordEncoder passwordEncoder;

    public SeedersService(
            ObjectMapper objectMapper,
            CompeticionRepository competicionRepository,
            TipoCompeticionRepository tipoCompeticionRepository,
            ClubRepository clubRepository,
            EntrenadorRepository entrenadorRepository,
            PaisRepository paisRepository,
            NacionalidadRepository nacionalidadRepository,
            PieRepository pieRepository,
            PosicionRepository posicionRepository,
            JugadorRepository jugadorRepository,
            PerfilJugadorRepository perfilJugadorRepository,
            TrayectoriaJugadorRepository trayectoriaJugadorRepository,
            PartidoRepository partidoRepository,
            ClasificacionLigaRepository clasificacionLigaRepository,
            EstadisticaJugadorRepository estadisticaJugadorRepository,
            PalmaresRepository palmaresRepository,
            IncidenciaRepository incidenciaRepository,
            MovimientoPlantillaRepository movimientoPlantillaRepository,
            TipoUsuarioRepository tipoUsuarioRepository,
            UsuarioRepository usuarioRepository,
            PasswordEncoder passwordEncoder) {
        this.objectMapper = objectMapper;
        this.competicionRepository = competicionRepository;
        this.tipoCompeticionRepository = tipoCompeticionRepository;
        this.clubRepository = clubRepository;
        this.entrenadorRepository = entrenadorRepository;
        this.paisRepository = paisRepository;
        this.nacionalidadRepository = nacionalidadRepository;
        this.pieRepository = pieRepository;
        this.posicionRepository = posicionRepository;
        this.jugadorRepository = jugadorRepository;
        this.perfilJugadorRepository = perfilJugadorRepository;
        this.trayectoriaJugadorRepository = trayectoriaJugadorRepository;
        this.partidoRepository = partidoRepository;
        this.clasificacionLigaRepository = clasificacionLigaRepository;
        this.estadisticaJugadorRepository = estadisticaJugadorRepository;
        this.palmaresRepository = palmaresRepository;
        this.incidenciaRepository = incidenciaRepository;
        this.movimientoPlantillaRepository = movimientoPlantillaRepository;
        this.tipoUsuarioRepository = tipoUsuarioRepository;
        this.usuarioRepository = usuarioRepository;
        this.passwordEncoder = passwordEncoder;
    }

    /**
     * Crea los tipos de usuario y las cuentas de prueba que falten. Una cuenta que ya existe
     * (mismo email) no se toca, para no pisar una contraseña cambiada desde la app.
     *
     * @return cuántas cuentas se crearon
     */
    @Transactional
    public int cargarUsuarios() {
        Map<String, TipoUsuario> tipos = new HashMap<>();
        for (TipoUsuario tipo : tipoUsuarioRepository.findAll()) {
            if (tipo.getNombre() != null) {
                tipos.putIfAbsent(tipo.getNombre().trim().toUpperCase(Locale.ROOT), tipo);
            }
        }
        int creadas = 0;
        for (CuentaPrueba cuenta : CUENTAS_PRUEBA) {
            TipoUsuario tipo = tipos.computeIfAbsent(cuenta.tipoUsuario(), nombre -> {
                TipoUsuario nuevo = new TipoUsuario();
                nuevo.setNombre(nombre);
                return tipoUsuarioRepository.save(nuevo);
            });
            if (usuarioRepository.existsByEmail(cuenta.email())) {
                continue;
            }
            Usuario usuario = new Usuario();
            usuario.setIdTipoUsuario(tipo);
            usuario.setPrimerNombre(cuenta.primerNombre());
            usuario.setSegundoNombre(cuenta.segundoNombre());
            usuario.setPrimerApellido(cuenta.primerApellido());
            usuario.setSegundoApellido(cuenta.segundoApellido());
            usuario.setEmail(cuenta.email());
            usuario.setPassword(passwordEncoder.encode(cuenta.password()));
            usuario.setEstado(true);
            usuarioRepository.save(usuario);
            creadas++;
        }
        if (creadas > 0) {
            log.info("Seed de usuarios: {} cuentas de prueba creadas", creadas);
        }
        return creadas;
    }

    public ArchivoLigas leerLigas(Resource recurso) throws IOException {
        try (InputStream entrada = recurso.getInputStream()) {
            return objectMapper.readValue(entrada, ArchivoLigas.class);
        }
    }

    public ArchivoPerfiles leerPerfiles(Resource recurso) throws IOException {
        try (InputStream entrada = recurso.getInputStream()) {
            return objectMapper.readValue(entrada, ArchivoPerfiles.class);
        }
    }

    /**
     * Carga los datos. Con reiniciar = true primero borra competiciones, clubes, entrenadores,
     * jugadores y todo lo que depende de ellos (perfiles, trayectorias, estadísticas, partidos,
     * incidencias, tablas, palmarés y movimientos de plantilla), incluidos los registros creados
     * a mano o por DataSeeder. Usuarios y catálogos (países, posiciones, pies) no se tocan.
     * Todo ocurre en una transacción: si la carga falla, no queda nada borrado.
     */
    @Transactional
    public Resumen cargar(ArchivoLigas archivoLigas, ArchivoPerfiles archivoPerfiles, boolean reiniciar) {
        if (reiniciar) {
            reiniciar();
        }
        Carga carga = new Carga();
        List<Liga> ligas = lista(archivoLigas.ligas()).stream().filter(liga -> liga.error() == null).toList();

        // 1. Competiciones y clubes (con su entrenador)
        for (Liga liga : ligas) {
            Competicion competicion = guardarCompeticion(liga, carga);
            Map<String, Club> clubesDeLiga = new HashMap<>();
            for (ClubLiga club : lista(liga.clubes())) {
                clubesDeLiga.put(club.id(), guardarClub(club, esFemenina(liga), carga));
            }
            carga.competicionPorLiga.put(liga.id(), competicion);
            carga.clubesPorLiga.put(liga.id(), clubesDeLiga);
        }

        // 2. Jugadores con su perfil y trayectoria
        for (Perfil perfil : lista(archivoPerfiles.perfiles())) {
            guardarJugador(perfil, carga);
        }

        // 3. Partidos, tablas, goleadores y campeón de cada liga
        for (Liga liga : ligas) {
            guardarPartidos(liga, carga);
            guardarTabla(liga, carga);
            guardarGoleadores(liga, carga);
            guardarCampeon(liga, carga);
        }

        Resumen resumen = carga.resumen();
        log.info("Seed de Wikipedia: {}", resumen);
        return resumen;
    }

    // Borra en orden para no romper las claves foráneas (primero lo que depende de otra tabla)
    private void reiniciar() {
        trayectoriaJugadorRepository.deleteAllInBatch();
        perfilJugadorRepository.deleteAllInBatch();
        estadisticaJugadorRepository.deleteAllInBatch();
        incidenciaRepository.deleteAllInBatch();
        partidoRepository.deleteAllInBatch();
        clasificacionLigaRepository.deleteAllInBatch();
        palmaresRepository.deleteAllInBatch();
        movimientoPlantillaRepository.deleteAllInBatch();
        jugadorRepository.deleteAllInBatch();
        clubRepository.deleteAllInBatch();
        entrenadorRepository.deleteAllInBatch();
        competicionRepository.deleteAllInBatch();
        log.info("Seed de Wikipedia: se borraron competiciones, clubes, jugadores y sus datos antes de cargar");
    }

    // ---------- competiciones y clubes ----------

    private Competicion guardarCompeticion(Liga liga, Carga carga) {
        int temporada = liga.temporada();
        List<LocalDate> fechas = lista(liga.partidos()).stream()
                .map(partido -> fecha(partido.fecha()))
                .filter(Objects::nonNull)
                .sorted()
                .toList();

        Competicion competicion = carga.competiciones.computeIfAbsent(
                clave(liga.nombre(), temporada), clave -> new Competicion());
        competicion.setNombreCompeticion(liga.nombre());
        competicion.setAnnoTemporada(temporada);
        // Sin fechas de partidos (ej. copa con solo la fase de grupos) se usa el año completo
        competicion.setFechaInicio(fechas.isEmpty() ? LocalDate.of(temporada, 1, 1) : fechas.get(0));
        competicion.setFechaTermino(fechas.isEmpty() ? LocalDate.of(temporada, 12, 31) : fechas.get(fechas.size() - 1));
        competicion.setTipoCompeticion(tipoCompeticion(liga.tipo() == null ? "Liga" : liga.tipo(), carga));
        carga.cuentaCompeticiones++;
        return competicionRepository.save(competicion);
    }

    private TipoCompeticion tipoCompeticion(String nombre, Carga carga) {
        return carga.tipos.computeIfAbsent(normalizar(nombre), clave -> {
            TipoCompeticion tipo = new TipoCompeticion();
            tipo.setNombreTipoCompeticion(nombre);
            return tipoCompeticionRepository.save(tipo);
        });
    }

    private Club guardarClub(ClubLiga datos, boolean femenina, Carga carga) {
        Club yaCargado = carga.clubesCargados.get(datos.codigo());
        if (yaCargado != null) {
            return yaCargado;
        }
        String nombre = nombreClub(datos.nombre(), femenina);
        // Si alguien ya creó el club a mano con el mismo nombre, se usa ese en vez de duplicarlo
        Club club = carga.clubPorCodigo.get(datos.codigo());
        if (club == null) {
            club = carga.clubSinCodigoPorNombre.remove(normalizar(nombre));
        }
        if (club == null) {
            club = new Club();
        }
        club.setCodigo(datos.codigo());
        club.setNombre(nombre);
        if (texto(datos.estadio()) != null) {
            club.setNombre_estadio(cortar(datos.estadio(), 255));
        }
        Entrenador entrenador = guardarEntrenador(datos.entrenador(), carga);
        if (entrenador != null) {
            club.setId_entrenador(entrenador.getIdEntrenador());
        }
        Club guardado = clubRepository.save(club);
        carga.clubesCargados.put(datos.codigo(), guardado);
        carga.cuentaClubes++;
        return guardado;
    }

    // Los equipos femeninos comparten nombre con el masculino del mismo club
    private static String nombreClub(String nombre, boolean femenina) {
        return femenina && !normalizar(nombre).contains("femenin") ? nombre + " (femenino)" : nombre;
    }

    private Entrenador guardarEntrenador(String nombreCompleto, Carga carga) {
        String nombre = texto(nombreCompleto);
        if (nombre == null) {
            return null;
        }
        return carga.entrenadores.computeIfAbsent(normalizar(nombre), clave -> {
            String[] partes = nombre.split("\\s+", 2);
            Entrenador entrenador = new Entrenador();
            entrenador.setPnombre(partes[0]);
            entrenador.setPapellido(partes.length > 1 ? partes[1] : "");
            return entrenadorRepository.save(entrenador);
        });
    }

    // ---------- jugadores ----------

    private void guardarJugador(Perfil perfil, Carga carga) {
        Club club = carga.clubesCargados.get(perfil.clubCodigo());
        Integer idNacionalidad = nacionalidad(perfil.nacionalidades(), carga);
        if (club == null || idNacionalidad == null || texto(perfil.nombre()) == null) {
            carga.cuentaJugadoresOmitidos++;
            log.warn("Jugador omitido (sin club, nacionalidad o nombre): {}", perfil.id());
            return;
        }

        Jugador jugador = carga.jugadorPorCodigo.get(perfil.id());
        if (jugador == null) {
            jugador = new Jugador();
            jugador.setEmailCreador(EMAIL_CREADOR);
        }
        String[] nombre = partirNombre(perfil.nombre(), perfil.nombreCompleto());
        jugador.setCodigo(perfil.id());
        jugador.setpNombre(nombre[0]);
        jugador.setsNombre(nombre[1]);
        jugador.setpApellido(nombre[2]);
        jugador.setsApellido(nombre[3]);
        jugador.setFechaNac(fecha(perfil.fechaNacimiento()));
        jugador.setIdNacionalidad(idNacionalidad);
        jugador.setAlturaM(perfil.altura());
        jugador.setIdClubActual(club.getId_club());
        jugador.setDorsal(perfil.dorsal());
        jugador.setPieDominante(pieDominante(perfil.pieHabil(), carga));
        jugador.setPosicionJugador(posicion(perfil.posicion(), carga));
        Jugador guardado = jugadorRepository.save(jugador);
        carga.jugadorPorCodigo.put(perfil.id(), guardado);
        carga.cuentaJugadores++;

        guardarPerfil(guardado, perfil, carga);
        guardarTrayectoria(guardado, perfil.trayectoria(), carga);
    }

    private void guardarPerfil(Jugador jugador, Perfil datos, Carga carga) {
        PerfilJugador perfil = carga.perfilPorJugador.get(jugador.getIdJugador());
        if (perfil == null) {
            perfil = new PerfilJugador();
            perfil.setJugador(jugador);
        }
        perfil.setNombreCompleto(cortar(datos.nombreCompleto(), 200));
        perfil.setApodo(cortar(datos.apodo(), 100));
        perfil.setLugarNacimiento(cortar(datos.lugarNacimiento(), 200));
        perfil.setPesoKg(datos.peso());
        perfil.setPosicionDetalle(cortar(datos.posicionDetalle(), 100));
        perfil.setDebut(cortar(datos.debut(), 200));
        perfil.setGolesEnClubes(datos.golesEnClubes());
        perfil.setResumen(cortar(datos.resumen(), 2000));
        perfil.setWikipediaUrl(cortar(datos.wikipedia(), 500));
        perfil.setFuente(datos.fuente() != null ? cortar(datos.fuente().nombre(), 100) : null);
        perfil.setLicencia(datos.fuente() != null ? cortar(datos.fuente().licencia(), 50) : null);

        Foto foto = datos.foto();
        perfil.setFotoUrl(foto != null ? cortar(foto.url(), 1000) : null);
        perfil.setFotoMiniaturaUrl(foto != null ? cortar(foto.miniatura(), 1000) : null);
        perfil.setFotoAutor(foto != null ? cortar(foto.autor(), 300) : null);
        perfil.setFotoLicencia(foto != null ? cortar(foto.licencia(), 100) : null);
        perfil.setFotoUrlLicencia(foto != null ? cortar(foto.urlLicencia(), 300) : null);
        perfil.setFotoPagina(foto != null ? cortar(foto.pagina(), 1000) : null);

        carga.perfilPorJugador.put(jugador.getIdJugador(), perfilJugadorRepository.save(perfil));
        carga.cuentaPerfiles++;
    }

    // La trayectoria se reemplaza completa en cada carga
    private void guardarTrayectoria(Jugador jugador, List<PasoTrayectoria> pasos, Carga carga) {
        List<TrayectoriaJugador> anteriores = carga.trayectoriaPorJugador.remove(jugador.getIdJugador());
        if (anteriores != null && !anteriores.isEmpty()) {
            trayectoriaJugadorRepository.deleteAll(anteriores);
        }
        List<TrayectoriaJugador> nuevos = new ArrayList<>();
        int orden = 0;
        for (PasoTrayectoria paso : lista(pasos)) {
            if (texto(paso.club()) == null) {
                continue;
            }
            TrayectoriaJugador fila = new TrayectoriaJugador();
            fila.setJugador(jugador);
            fila.setOrden(orden++);
            fila.setClub(cortar(paso.club(), 150));
            fila.setAnioDesde(paso.desde());
            fila.setAnioHasta(paso.hasta());
            fila.setActual(paso.actual());
            fila.setPrestamo(paso.prestamo());
            nuevos.add(fila);
        }
        trayectoriaJugadorRepository.saveAll(nuevos);
        carga.cuentaPasosTrayectoria += nuevos.size();
    }

    private Integer nacionalidad(List<String> paises, Carga carga) {
        String nombrePais = lista(paises).stream().map(SeedersService::texto)
                .filter(Objects::nonNull).findFirst().orElse(null);
        if (nombrePais == null) {
            return null;
        }
        Pais pais = carga.paises.computeIfAbsent(normalizar(nombrePais), clave -> {
            Pais nuevo = new Pais();
            nuevo.setNombre(nombrePais);
            return paisRepository.save(nuevo);
        });
        Nacionalidad nacionalidad = carga.nacionalidadPorPais.computeIfAbsent(pais.getId_pais(), id -> {
            Nacionalidad nueva = new Nacionalidad();
            nueva.setPais(pais);
            nueva.setNombre(GENTILICIOS.getOrDefault(normalizar(nombrePais), nombrePais));
            return nacionalidadRepository.save(nueva);
        });
        return nacionalidad.getId_nacionalidad();
    }

    private PieDominante pieDominante(String pieHabil, Carga carga) {
        String pie = normalizar(pieHabil == null ? "" : pieHabil);
        String descripcion;
        if (pie.startsWith("diestr") || pie.startsWith("derech")) {
            descripcion = "Derecho";
        } else if (pie.startsWith("zurd") || pie.startsWith("izquierd")) {
            descripcion = "Izquierdo";
        } else if (pie.startsWith("ambidiestr") || pie.startsWith("ambos")) {
            descripcion = "Ambidiestro";
        } else {
            descripcion = PIE_NO_INFORMADO;
        }
        return carga.pies.computeIfAbsent(normalizar(descripcion), clave -> {
            PieDominante nuevo = new PieDominante();
            nuevo.setDescripcion(descripcion);
            return pieRepository.save(nuevo);
        });
    }

    private PosicionJugador posicion(String nombre, Carga carga) {
        String descripcion = texto(nombre) != null ? nombre : POSICION_NO_INFORMADA;
        return carga.posiciones.computeIfAbsent(normalizar(descripcion), clave -> {
            PosicionJugador nueva = new PosicionJugador();
            nueva.setDescripcion(descripcion);
            return posicionRepository.save(nueva);
        });
    }

    /**
     * Separa el nombre visible ("Bastián San Juan") en primer nombre y primer apellido, y usa el
     * nombre completo ("Bastián Eladio San Juan Martínez") para el segundo nombre y apellido.
     * Devuelve [pNombre, sNombre, pApellido, sApellido].
     */
    static String[] partirNombre(String visible, String completo) {
        List<String> partes = palabras(visible);
        List<String> partesCompleto = palabras(completo);
        String pNombre = partes.get(0);
        String pApellido;
        if (partes.size() > 1) {
            pApellido = String.join(" ", partes.subList(1, partes.size()));
        } else if (partesCompleto.size() > 1) {
            pApellido = partesCompleto.get(partesCompleto.size() - 1);
        } else {
            pApellido = pNombre; // un solo nombre (ej. "Vozinha") y el apellido es obligatorio
        }

        String sNombre = "";
        String sApellido = "";
        List<String> apellido = palabras(pApellido);
        if (partes.size() > 1 && partesCompleto.size() > partes.size()
                && normalizar(partesCompleto.get(0)).equals(normalizar(pNombre))) {
            int inicio = buscarSecuencia(partesCompleto, apellido);
            if (inicio > 0) {
                sNombre = String.join(" ", partesCompleto.subList(1, inicio));
                sApellido = String.join(" ", partesCompleto.subList(inicio + apellido.size(), partesCompleto.size()));
            }
        }
        return new String[] { pNombre, sNombre, pApellido, sApellido };
    }

    private static int buscarSecuencia(List<String> palabras, List<String> buscadas) {
        for (int i = 1; i + buscadas.size() <= palabras.size(); i++) {
            boolean coincide = true;
            for (int k = 0; k < buscadas.size() && coincide; k++) {
                coincide = normalizar(palabras.get(i + k)).equals(normalizar(buscadas.get(k)));
            }
            if (coincide) {
                return i;
            }
        }
        return -1;
    }

    // ---------- partidos, tablas, goleadores y campeones ----------

    private void guardarPartidos(Liga liga, Carga carga) {
        Competicion competicion = carga.competicionPorLiga.get(liga.id());
        Map<String, Club> clubes = carga.clubesPorLiga.get(liga.id());
        for (PartidoLiga datos : lista(liga.partidos())) {
            LocalDate fecha = fecha(datos.fecha());
            Club local = clubes.get(datos.localId());
            Club visita = clubes.get(datos.visitaId());
            // La tabla partido exige fecha y marcador: se omiten los que no los tienen
            if (fecha == null || datos.golesLocal() == null || datos.golesVisita() == null
                    || local == null || visita == null || local == visita) {
                carga.cuentaPartidosOmitidos++;
                continue;
            }
            Partido partido = carga.partidos.computeIfAbsent(
                    clave(competicion.getIdCompeticion(), local.getId_club(), visita.getId_club(), fecha),
                    clave -> new Partido());
            partido.setIdCompeticion(competicion.getIdCompeticion());
            partido.setIdClubLocal(local.getId_club());
            partido.setIdClubVisitante(visita.getId_club());
            partido.setFechaPartido(fecha);
            partido.setGolesLocal(datos.golesLocal());
            partido.setGolesVisitante(datos.golesVisita());
            partido.setJornada(datos.jornada());
            partido.setFase(cortar(nombreFase(datos.fase()), 100));
            partido.setEstadio(cortar(datos.estadio(), 200));
            partido.setPenalesLocal(datos.penales() != null ? datos.penales().local() : null);
            partido.setPenalesVisitante(datos.penales() != null ? datos.penales().visita() : null);
            partidoRepository.save(partido);
            carga.cuentaPartidos++;
        }
    }

    // "Resultados / Primera rueda" -> "Primera rueda"; "Fase final / Cuartos de final / A - B" -> "Cuartos de final"
    static String nombreFase(String fase) {
        if (texto(fase) == null) {
            return null;
        }
        List<String> partes = Arrays.stream(fase.split(" / "))
                .filter(parte -> !parte.equalsIgnoreCase("Resultados"))
                .toList();
        if (partes.isEmpty()) {
            return fase;
        }
        List<String> utiles = partes.size() >= 3 ? partes.subList(0, 2) : partes;
        return utiles.get(utiles.size() - 1);
    }

    private void guardarTabla(Liga liga, Carga carga) {
        Competicion competicion = carga.competicionPorLiga.get(liga.id());
        Map<String, Club> clubes = carga.clubesPorLiga.get(liga.id());
        List<PosicionLiga> filas = lista(liga.posiciones());
        boolean variasTablas = filas.stream().map(PosicionLiga::grupo).distinct().count() > 1;
        for (PosicionLiga datos : filas) {
            Club club = clubes.get(datos.clubId());
            if (club == null) {
                continue;
            }
            String grupo = variasTablas ? cortar(datos.grupo(), 100) : null;
            ClasificacionLiga fila = carga.clasificaciones.computeIfAbsent(
                    clave(competicion.getIdCompeticion(), club.getId_club(), grupo), clave -> new ClasificacionLiga());
            fila.setIdCompeticion(competicion.getIdCompeticion());
            fila.setIdClub(club.getId_club());
            fila.setGrupo(grupo);
            fila.setPuntos(valor(datos.puntos()));
            fila.setPartidosJugados(valor(datos.pj()));
            fila.setPartidosGanados(valor(datos.pg()));
            fila.setPartidosEmpatados(valor(datos.pe()));
            fila.setPartidosPerdidos(valor(datos.pp()));
            fila.setGolesAFavor(valor(datos.gf()));
            fila.setGolesEnContra(valor(datos.gc()));
            fila.setDiferenciaGoles(valor(datos.gf()) - valor(datos.gc()));
            fila.setJornadaActual(valor(datos.pj()));
            clasificacionLigaRepository.save(fila);
            carga.cuentaFilasTabla++;
        }
    }

    private void guardarGoleadores(Liga liga, Carga carga) {
        Competicion competicion = carga.competicionPorLiga.get(liga.id());
        for (GoleadorLiga goleador : lista(liga.goleadores())) {
            Jugador jugador = goleador.jugadorId() != null ? carga.jugadorPorCodigo.get(goleador.jugadorId()) : null;
            if (jugador == null || goleador.goles() == null) {
                continue;
            }
            EstadisticaJugador estadistica = carga.estadisticas.computeIfAbsent(
                    clave(jugador.getIdJugador(), competicion.getIdCompeticion(), liga.temporada()), clave -> {
                        // La fuente solo trae goles (y a veces partidos): el resto queda sin dato
                        EstadisticaJugador nueva = new EstadisticaJugador();
                        nueva.setAsistencias(null);
                        nueva.setTarjetasAmarillas(null);
                        nueva.setTarjetasRojas(null);
                        nueva.setMinutosJugados(null);
                        return nueva;
                    });
            estadistica.setIdJugador(jugador.getIdJugador());
            estadistica.setIdCompeticion(competicion.getIdCompeticion());
            estadistica.setTemporada(liga.temporada());
            estadistica.setGoles(goleador.goles());
            estadistica.setPartidosJugados(goleador.partidos());
            estadisticaJugadorRepository.save(estadistica);
            carga.cuentaGoleadores++;
        }
    }

    private void guardarCampeon(Liga liga, Carga carga) {
        if (liga.campeon() == null) {
            return;
        }
        Club club = carga.clubesPorLiga.get(liga.id()).get(liga.campeon().clubId());
        LocalDate anno = LocalDate.of(liga.temporada(), 12, 31);
        String clave = clave(liga.nombre(), anno);
        if (club == null || carga.palmares.containsKey(clave)) {
            return;
        }
        Palmares titulo = new Palmares();
        titulo.setClub(club);
        titulo.setNombreTitulo(liga.nombre());
        titulo.setAnno(anno);
        titulo.setTipo(liga.tipo());
        carga.palmares.put(clave, palmaresRepository.save(titulo));
        carga.cuentaCampeones++;
    }

    // ---------- estado de una carga ----------

    /** Tablas leídas una sola vez al empezar, más los contadores del resumen. */
    private final class Carga {
        final Map<String, Competicion> competiciones = porClave(competicionRepository.findAll(),
                c -> clave(c.getNombreCompeticion(), c.getAnnoTemporada()));
        final Map<String, TipoCompeticion> tipos = porClave(tipoCompeticionRepository.findAll(),
                t -> normalizar(t.getNombreTipoCompeticion()));
        final Map<String, Club> clubPorCodigo = porClave(
                clubRepository.findAll().stream().filter(c -> c.getCodigo() != null).toList(), Club::getCodigo);
        final Map<String, Club> clubSinCodigoPorNombre = porClave(
                clubRepository.findAll().stream().filter(c -> c.getCodigo() == null && c.getNombre() != null).toList(),
                c -> normalizar(c.getNombre()));
        final Map<String, Entrenador> entrenadores = porClave(entrenadorRepository.findAll(),
                e -> normalizar((e.getPnombre() + " " + e.getPapellido()).trim()));
        final Map<String, Pais> paises = porClave(paisRepository.findAll(), p -> normalizar(p.getNombre()));
        final Map<Integer, Nacionalidad> nacionalidadPorPais = porClave(
                nacionalidadRepository.findAll().stream().filter(n -> n.getPais() != null).toList(),
                n -> n.getPais().getId_pais());
        final Map<String, PieDominante> pies = porClave(pieRepository.findAll(), p -> normalizar(p.getDescripcion()));
        final Map<String, PosicionJugador> posiciones = porClave(posicionRepository.findAll(),
                p -> normalizar(p.getDescripcion()));
        final Map<String, Jugador> jugadorPorCodigo = porClave(
                jugadorRepository.findAll().stream().filter(j -> j.getCodigo() != null).toList(), Jugador::getCodigo);
        final Map<Integer, PerfilJugador> perfilPorJugador = porClave(perfilJugadorRepository.findAll(),
                p -> p.getJugador().getIdJugador());
        final Map<Integer, List<TrayectoriaJugador>> trayectoriaPorJugador = trayectoriaJugadorRepository.findAll()
                .stream().collect(Collectors.groupingBy(t -> t.getJugador().getIdJugador()));
        final Map<String, Partido> partidos = porClave(partidoRepository.findAll(),
                p -> clave(p.getIdCompeticion(), p.getIdClubLocal(), p.getIdClubVisitante(), p.getFechaPartido()));
        final Map<String, ClasificacionLiga> clasificaciones = porClave(clasificacionLigaRepository.findAll(),
                c -> clave(c.getIdCompeticion(), c.getIdClub(), c.getGrupo()));
        final Map<String, EstadisticaJugador> estadisticas = porClave(
                estadisticaJugadorRepository.findAll().stream().filter(e -> e.getIdCompeticion() != null).toList(),
                e -> clave(e.getIdJugador(), e.getIdCompeticion(), e.getTemporada()));
        final Map<String, Palmares> palmares = porClave(palmaresRepository.findAll(),
                p -> clave(p.getNombreTitulo(), p.getAnno()));

        final Map<String, Club> clubesCargados = new HashMap<>();
        final Map<Integer, Competicion> competicionPorLiga = new HashMap<>();
        final Map<Integer, Map<String, Club>> clubesPorLiga = new HashMap<>();

        int cuentaCompeticiones;
        int cuentaClubes;
        int cuentaJugadores;
        int cuentaPerfiles;
        int cuentaPasosTrayectoria;
        int cuentaPartidos;
        int cuentaPartidosOmitidos;
        int cuentaFilasTabla;
        int cuentaGoleadores;
        int cuentaCampeones;
        int cuentaJugadoresOmitidos;

        Resumen resumen() {
            return new Resumen(cuentaCompeticiones, cuentaClubes, cuentaJugadores, cuentaPerfiles,
                    cuentaPasosTrayectoria, cuentaPartidos, cuentaPartidosOmitidos, cuentaFilasTabla,
                    cuentaGoleadores, cuentaCampeones, cuentaJugadoresOmitidos);
        }
    }

    // ---------- utilidades ----------

    private static <K, V> Map<K, V> porClave(List<V> elementos, Function<V, K> clave) {
        Map<K, V> mapa = new HashMap<>();
        for (V elemento : elementos) {
            mapa.putIfAbsent(clave.apply(elemento), elemento);
        }
        return mapa;
    }

    private static String clave(Object... partes) {
        return Arrays.stream(partes).map(String::valueOf).collect(Collectors.joining("|"));
    }

    private static boolean esFemenina(Liga liga) {
        return "femenino".equalsIgnoreCase(liga.genero());
    }

    private static <T> List<T> lista(List<T> elementos) {
        return elementos == null ? List.of() : elementos;
    }

    private static int valor(Integer numero) {
        return numero == null ? 0 : numero;
    }

    private static LocalDate fecha(String iso) {
        return texto(iso) == null ? null : LocalDate.parse(iso);
    }

    // null si el texto viene vacío
    static String texto(String texto) {
        return texto == null || texto.isBlank() ? null : texto.trim();
    }

    private static String cortar(String texto, int maximo) {
        String limpio = texto(texto);
        return limpio == null || limpio.length() <= maximo ? limpio : limpio.substring(0, maximo);
    }

    private static List<String> palabras(String texto) {
        String limpio = texto(texto);
        return limpio == null ? List.of() : Arrays.asList(limpio.split("\\s+"));
    }

    // Minúsculas y sin tildes, para comparar nombres
    static String normalizar(String texto) {
        return Normalizer.normalize(texto == null ? "" : texto, Normalizer.Form.NFD)
                .replaceAll("\\p{M}", "")
                .toLowerCase(Locale.ROOT)
                .trim();
    }
}
