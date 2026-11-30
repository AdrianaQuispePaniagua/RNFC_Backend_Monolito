package com.rnfc.monolito.jugador;

import static org.hamcrest.Matchers.hasItem;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.request.MockHttpServletRequestBuilder;
import org.springframework.transaction.annotation.Transactional;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.rnfc.monolito.club.repository.ClubRepository;
import com.rnfc.monolito.geo.repository.NacionalidadRepository;
import com.rnfc.monolito.jugador.repository.JugadorRepository;
import com.rnfc.monolito.jugador.repository.PerfilJugadorRepository;
import com.rnfc.monolito.jugador.repository.PieRepository;
import com.rnfc.monolito.jugador.repository.PosicionRepository;

/**
 * Flujo del panel "Mis jugadores" con las cuentas de prueba: el gestor crea un jugador con su
 * perfil y trayectoria, y solo él (o el administrador) puede cambiarlo.
 */
@SpringBootTest
@AutoConfigureMockMvc
@Transactional
class JugadorGestorIntegrationTest {

    private static final String PERFIL = """
            {"nombreCompleto":"Juan Felipe Prueba Gestor","apodo":"Pipe","lugarNacimiento":"Talca, Chile",
             "pesoKg":74,"posicionDetalle":"Volante mixto","debut":"2019 (Rangers)","golesEnClubes":15,
             "resumen":"Volante formado en Rangers.","fotoUrl":"https://example.org/pipe.jpg",
             "fotoAutor":"Club Rangers","fotoLicencia":"CC BY 4.0",
             "fotoUrlLicencia":"https://creativecommons.org/licenses/by/4.0/",
             "trayectoria":[{"club":"Rangers","anioDesde":2019,"anioHasta":2022,"actual":false,"prestamo":false},
                            {"club":"Colo-Colo","anioDesde":2023,"actual":true,"prestamo":false}]}
            """;

    @Autowired
    private MockMvc mockMvc;
    @Autowired
    private ObjectMapper objectMapper;
    @Autowired
    private JugadorRepository jugadorRepository;
    @Autowired
    private PerfilJugadorRepository perfilJugadorRepository;
    @Autowired
    private NacionalidadRepository nacionalidadRepository;
    @Autowired
    private ClubRepository clubRepository;
    @Autowired
    private PieRepository pieRepository;
    @Autowired
    private PosicionRepository posicionRepository;

    private String gestor;
    private String usuario;
    private String admin;

    @BeforeEach
    void iniciarSesiones() throws Exception {
        gestor = token("gestor@rnfc.cl", "gestor123");
        usuario = token("usuario@rnfc.cl", "usuario123");
        admin = token("admin@rnfc.cl", "admin123");
    }

    @Test
    void gestorCreaJugadorConPerfilYSoloElOElAdminPuedenCambiarlo() throws Exception {
        String creado = mockMvc.perform(conSesion(post("/api/jugadores"), gestor).content(jugador(8)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.emailCreador").value("gestor@rnfc.cl"))
                .andReturn().getResponse().getContentAsString();
        int id = objectMapper.readTree(creado).path("idJugador").asInt();
        String rutaPerfil = "/api/jugadores/" + id + "/perfil";

        mockMvc.perform(conSesion(put(rutaPerfil), gestor).content(PERFIL))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.perfil.apodo").value("Pipe"))
                .andExpect(jsonPath("$.trayectoria.length()").value(2))
                .andExpect(jsonPath("$.trayectoria[1].anioHasta").doesNotExist());
        // El perfil se lee sin sesión
        mockMvc.perform(get(rutaPerfil))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.perfil.lugarNacimiento").value("Talca, Chile"));
        mockMvc.perform(conSesion(get("/api/jugadores/mios"), gestor))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[*].idJugador", hasItem(id)));

        // Editar la ficha no le quita el jugador al gestor
        mockMvc.perform(conSesion(put("/api/jugadores/" + id), gestor).content(jugador(10)))
                .andExpect(status().isOk());
        assertEquals("gestor@rnfc.cl", jugadorRepository.findById(id).orElseThrow().getEmailCreador());
        assertEquals(10, jugadorRepository.findById(id).orElseThrow().getDorsal());

        // Ni un usuario común ni alguien sin sesión pueden cambiarlo; el admin sí
        mockMvc.perform(conSesion(put(rutaPerfil), usuario).content(PERFIL)).andExpect(status().isForbidden());
        mockMvc.perform(put(rutaPerfil).contentType(MediaType.APPLICATION_JSON).content(PERFIL))
                .andExpect(status().isForbidden());
        mockMvc.perform(conSesion(delete("/api/jugadores/" + id), usuario)).andExpect(status().isForbidden());
        mockMvc.perform(conSesion(put(rutaPerfil), admin).content(PERFIL)).andExpect(status().isOk());

        mockMvc.perform(conSesion(delete("/api/jugadores/" + id), gestor)).andExpect(status().isOk());
        assertFalse(jugadorRepository.existsById(id));
        assertTrue(perfilJugadorRepository.findByJugador_IdJugador(id).isEmpty());
    }

    @Test
    void gestorNoPuedeCambiarJugadoresQueNoCreo() throws Exception {
        // Los de prueba de DataSeeder los creó el admin
        int ajeno = jugadorRepository.findByEmailCreador("admin@rnfc.cl").get(0).getIdJugador();

        mockMvc.perform(conSesion(put("/api/jugadores/" + ajeno + "/perfil"), gestor).content(PERFIL))
                .andExpect(status().isForbidden());
        mockMvc.perform(conSesion(delete("/api/jugadores/" + ajeno), gestor)).andExpect(status().isForbidden());
        assertTrue(jugadorRepository.existsById(ajeno));
    }

    @Test
    void perfilRechazaEnlacesQueNoSonHttp() throws Exception {
        int id = objectMapper.readTree(mockMvc.perform(conSesion(post("/api/jugadores"), gestor).content(jugador(8)))
                .andReturn().getResponse().getContentAsString()).path("idJugador").asInt();

        mockMvc.perform(conSesion(put("/api/jugadores/" + id + "/perfil"), gestor)
                        .content("{\"fotoUrlLicencia\":\"javascript:alert(1)\"}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.fotoUrlLicencia").exists());
        mockMvc.perform(conSesion(put("/api/jugadores/" + id + "/perfil"), gestor)
                        .content("{\"trayectoria\":[{\"club\":\"Rangers\",\"anioDesde\":2022,\"anioHasta\":2019}]}"))
                .andExpect(status().isBadRequest());
    }

    @Test
    void elDorsalEsUnicoDentroDelClub() throws Exception {
        int primero = crear(jugador("Juan", "Prueba", 7));
        int segundo = crear(jugador("Pedro", "Dorsal", 7));

        // El 7 pasa al segundo y el primero queda sin dorsal
        assertNull(jugadorRepository.findById(primero).orElseThrow().getDorsal());
        assertEquals(7, jugadorRepository.findById(segundo).orElseThrow().getDorsal());

        // Guardar de nuevo con su mismo dorsal no se lo quita
        mockMvc.perform(conSesion(put("/api/jugadores/" + segundo), gestor).content(jugador("Pedro", "Dorsal", 7)))
                .andExpect(status().isOk());
        assertEquals(7, jugadorRepository.findById(segundo).orElseThrow().getDorsal());

        mockMvc.perform(conSesion(post("/api/jugadores"), gestor).content(jugador("Ana", "Rango", 100)))
                .andExpect(status().isBadRequest());
    }

    private int crear(String cuerpo) throws Exception {
        String creado = mockMvc.perform(conSesion(post("/api/jugadores"), gestor).content(cuerpo))
                .andExpect(status().isCreated())
                .andReturn().getResponse().getContentAsString();
        return objectMapper.readTree(creado).path("idJugador").asInt();
    }

    private String jugador(int dorsal) {
        return jugador("Juan", "Prueba", dorsal);
    }

    private String jugador(String nombre, String apellido, int dorsal) {
        return """
                {"pNombre":"%s","sNombre":"Felipe","pApellido":"%s","sApellido":"Gestor",
                 "fechaNac":"14-03-2001","idNacionalidad":%d,"idClubActual":%d,"alturaM":1.78,"dorsal":%d,
                 "pieDominante":{"idPieDominante":%d},"posicionJugador":{"idPosicionJugador":%d}}
                """.formatted(
                nombre,
                apellido,
                nacionalidadRepository.findAll().get(0).getId_nacionalidad(),
                clubRepository.findAll().get(0).getId_club(),
                dorsal,
                pieRepository.findAll().get(0).getIdPieDominante(),
                posicionRepository.findAll().get(0).getIdPosicionJugador());
    }

    private String token(String email, String password) throws Exception {
        String respuesta = mockMvc.perform(post("/api/usuarios/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"email\":\"" + email + "\",\"password\":\"" + password + "\"}"))
                .andExpect(status().isOk())
                .andReturn().getResponse().getContentAsString();
        return objectMapper.readTree(respuesta).path("token").asText();
    }

    private static MockHttpServletRequestBuilder conSesion(MockHttpServletRequestBuilder peticion, String token) {
        return peticion.header(HttpHeaders.AUTHORIZATION, "Bearer " + token).contentType(MediaType.APPLICATION_JSON);
    }
}
