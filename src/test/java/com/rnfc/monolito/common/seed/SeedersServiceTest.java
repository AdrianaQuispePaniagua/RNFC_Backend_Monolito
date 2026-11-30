package com.rnfc.monolito.common.seed;

import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.util.List;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.core.io.ClassPathResource;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.annotation.Transactional;

import com.rnfc.monolito.clasificacionliga.repository.ClasificacionLigaRepository;
import com.rnfc.monolito.club.model.Club;
import com.rnfc.monolito.club.repository.ClubRepository;
import com.rnfc.monolito.club.repository.PalmaresRepository;
import com.rnfc.monolito.common.seed.DatosSeedWikipedia.ArchivoLigas;
import com.rnfc.monolito.common.seed.DatosSeedWikipedia.ArchivoPerfiles;
import com.rnfc.monolito.common.seed.SeedersService.CuentaPrueba;
import com.rnfc.monolito.common.seed.SeedersService.Resumen;
import com.rnfc.monolito.competicion.model.Competicion;
import com.rnfc.monolito.competicion.repository.CompeticionRepository;
import com.rnfc.monolito.geo.repository.NacionalidadRepository;
import com.rnfc.monolito.jugador.model.Jugador;
import com.rnfc.monolito.jugador.model.PerfilJugador;
import com.rnfc.monolito.jugador.model.TrayectoriaJugador;
import com.rnfc.monolito.jugador.repository.JugadorRepository;
import com.rnfc.monolito.jugador.repository.PerfilJugadorRepository;
import com.rnfc.monolito.jugador.repository.TrayectoriaJugadorRepository;
import com.rnfc.monolito.partido.model.Partido;
import com.rnfc.monolito.partido.repository.PartidoRepository;

/**
 * Carga los JSON reales de src/main/resources/seed en H2. La transacción se revierte al final.
 */
@SpringBootTest
@AutoConfigureMockMvc
@Transactional
class SeedersServiceTest {

    @Autowired
    private MockMvc mockMvc;
    @Autowired
    private SeedersService servicio;
    @Autowired
    private JugadorRepository jugadorRepository;
    @Autowired
    private PerfilJugadorRepository perfilJugadorRepository;
    @Autowired
    private TrayectoriaJugadorRepository trayectoriaJugadorRepository;
    @Autowired
    private ClubRepository clubRepository;
    @Autowired
    private CompeticionRepository competicionRepository;
    @Autowired
    private PartidoRepository partidoRepository;
    @Autowired
    private ClasificacionLigaRepository clasificacionLigaRepository;
    @Autowired
    private PalmaresRepository palmaresRepository;
    @Autowired
    private NacionalidadRepository nacionalidadRepository;

    private Resumen cargarSeed() throws Exception {
        return cargarSeed(false);
    }

    private Resumen cargarSeed(boolean reiniciar) throws Exception {
        ArchivoLigas ligas = servicio.leerLigas(new ClassPathResource("seed/ligas.json"));
        ArchivoPerfiles perfiles = servicio.leerPerfiles(new ClassPathResource("seed/perfiles-jugadores.json"));
        return servicio.cargar(ligas, perfiles, reiniciar);
    }

    @Test
    void cargaLasLigasYJugadoresDeWikipedia() throws Exception {
        long jugadoresAntes = jugadorRepository.count();
        long clubesAntes = clubRepository.count();
        long partidosAntes = partidoRepository.count();
        long tablaAntes = clasificacionLigaRepository.count();
        long titulosAntes = palmaresRepository.count();

        Resumen resumen = cargarSeed();

        assertEquals(7, resumen.competiciones());
        assertEquals(59, resumen.clubes());
        assertEquals(0, resumen.jugadoresOmitidos());
        assertEquals(resumen.jugadores(), resumen.perfiles());
        // Se omiten los partidos sin fecha o sin marcador: fases de grupos de las copas y partidos por jugar
        assertEquals(646, resumen.partidos());
        assertEquals(153, resumen.partidosOmitidos());
        assertEquals(121, resumen.filasTabla());
        assertEquals(5, resumen.campeones());
        assertTrue(resumen.goleadores() > 0);

        // Filas que realmente quedaron en la base
        assertEquals(jugadoresAntes + resumen.jugadores(), jugadorRepository.count());
        assertEquals(resumen.jugadores(), perfilJugadorRepository.count());
        assertEquals(resumen.pasosTrayectoria(), trayectoriaJugadorRepository.count());
        assertEquals(clubesAntes + 59, clubRepository.count());
        assertEquals(partidosAntes + 646, partidoRepository.count());
        assertEquals(tablaAntes + 121, clasificacionLigaRepository.count());
        assertEquals(titulosAntes + 5, palmaresRepository.count());
    }

    @Test
    void cargarDosVecesNoDuplicaNada() throws Exception {
        cargarSeed();
        long jugadores = jugadorRepository.count();
        long perfiles = perfilJugadorRepository.count();
        long trayectoria = trayectoriaJugadorRepository.count();
        long clubes = clubRepository.count();
        long competiciones = competicionRepository.count();
        long partidos = partidoRepository.count();
        long tabla = clasificacionLigaRepository.count();
        long titulos = palmaresRepository.count();

        cargarSeed();

        assertEquals(jugadores, jugadorRepository.count());
        assertEquals(perfiles, perfilJugadorRepository.count());
        assertEquals(trayectoria, trayectoriaJugadorRepository.count());
        assertEquals(clubes, clubRepository.count());
        assertEquals(competiciones, competicionRepository.count());
        assertEquals(partidos, partidoRepository.count());
        assertEquals(tabla, clasificacionLigaRepository.count());
        assertEquals(titulos, palmaresRepository.count());
    }

    @Test
    void reiniciarBorraLoAnteriorYCargaDeNuevo() throws Exception {
        cargarSeed();
        Club aMano = new Club();
        aMano.setNombre("Club creado a mano");
        clubRepository.save(aMano);

        Resumen resumen = cargarSeed(true);

        // Solo quedan los datos del seed: ni el club a mano ni los de prueba de DataSeeder
        assertFalse(clubRepository.findAll().stream().anyMatch(club -> club.getCodigo() == null));
        assertEquals(59, clubRepository.count());
        assertEquals(resumen.jugadores(), jugadorRepository.count());
        assertEquals(7, competicionRepository.count());
        assertEquals(646, partidoRepository.count());
        assertEquals(121, clasificacionLigaRepository.count());
        assertEquals(5, palmaresRepository.count());
    }

    @Test
    void guardaPerfilFotoYTrayectoriaDelJugador() throws Exception {
        cargarSeed();

        Jugador gotti = jugadorRepository.findByCodigo("gustavo-gotti").orElseThrow();
        assertEquals("Gustavo", gotti.getpNombre());
        assertEquals("Gotti", gotti.getpApellido());
        assertEquals(11, gotti.getDorsal());
        assertEquals("Argentina", nacionalidadRepository.findById(gotti.getIdNacionalidad()).orElseThrow().getNombre());

        PerfilJugador perfil = perfilJugadorRepository.findByJugador_IdJugador(gotti.getIdJugador()).orElseThrow();
        assertEquals("CC BY 4.0", perfil.getFotoLicencia());
        assertNotNull(perfil.getFotoAutor());
        assertTrue(perfil.getFotoUrl().startsWith("https://upload.wikimedia.org/"));
        assertEquals("CC BY-SA 4.0", perfil.getLicencia());

        List<TrayectoriaJugador> trayectoria =
                trayectoriaJugadorRepository.findByJugador_IdJugadorOrderByOrdenAsc(gotti.getIdJugador());
        assertFalse(trayectoria.isEmpty());
        assertEquals("Instituto de Córdoba", trayectoria.get(0).getClub());
    }

    @Test
    void elPerfilSePuedeConsultarPorLaApi() throws Exception {
        cargarSeed();
        Integer idGotti = jugadorRepository.findByCodigo("gustavo-gotti").orElseThrow().getIdJugador();

        mockMvc.perform(get("/api/jugadores/{id}/perfil", idGotti))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.perfil.fotoLicencia").value("CC BY 4.0"))
                .andExpect(jsonPath("$.perfil.jugador.idJugador").value(idGotti))
                .andExpect(jsonPath("$.trayectoria[0].club").value("Instituto de Córdoba"));

        mockMvc.perform(get("/api/jugadores/{id}/perfil", -1))
                .andExpect(status().isNotFound());
    }

    @Test
    void guardaFaseEstadioYPenalesDeLaFinal() throws Exception {
        cargarSeed();

        Competicion ascenso = competicionRepository.findFirstByNombreCompeticionAndAnnoTemporada("Liga de Ascenso", 2026)
                .orElseThrow();
        Partido finalAscenso = partidoRepository.findByIdCompeticion(ascenso.getIdCompeticion()).stream()
                .filter(partido -> "Final".equals(partido.getFase()))
                .findFirst()
                .orElseThrow();
        assertEquals(5, finalAscenso.getPenalesLocal());
        assertEquals(4, finalAscenso.getPenalesVisitante());
        assertNotNull(finalAscenso.getEstadio());
    }

    @Test
    void lasCuentasDelPanelDeLoginInicianSesionConSuRol() throws Exception {
        // DataSeeder ya las creó al arrancar: repetir la carga no duplica
        assertEquals(0, servicio.cargarUsuarios());

        for (CuentaPrueba cuenta : SeedersService.CUENTAS_PRUEBA) {
            mockMvc.perform(post("/api/usuarios/login")
                            .contentType(MediaType.APPLICATION_JSON)
                            .content("{\"email\":\"" + cuenta.email() + "\",\"password\":\"" + cuenta.password() + "\"}"))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.token").isNotEmpty())
                    .andExpect(jsonPath("$.usuario.primerNombre").value(cuenta.primerNombre()))
                    .andExpect(jsonPath("$.usuario.idTipoUsuario.nombre").value(cuenta.tipoUsuario()));
        }
    }

    @Test
    void separaNombresYApellidos() {
        assertArrayEquals(new String[] { "Bastián", "Eladio", "San Juan", "Martínez" },
                SeedersService.partirNombre("Bastián San Juan", "Bastián Eladio San Juan Martínez"));
        assertArrayEquals(new String[] { "Gustavo", "", "Gotti", "" },
                SeedersService.partirNombre("Gustavo Gotti", null));
        assertArrayEquals(new String[] { "Vozinha", "", "Dias", "" },
                SeedersService.partirNombre("Vozinha", "Josimar Dias"));
    }

    @Test
    void acortaElNombreDeLaFase() {
        assertEquals("Primera rueda", SeedersService.nombreFase("Resultados / Primera rueda"));
        assertEquals("Cuartos de final",
                SeedersService.nombreFase("Fase final / Cuartos de final / Colo-Colo - Deportes Iquique"));
        assertEquals("Final", SeedersService.nombreFase("Final"));
        assertEquals("Grupo A", SeedersService.nombreFase("Grupo A"));
    }
}
