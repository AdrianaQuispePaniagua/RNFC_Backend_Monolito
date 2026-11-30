package com.rnfc.monolito.common.config;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.options;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.test.web.servlet.MockMvc;

import com.rnfc.monolito.jugador.repository.JugadorRepository;
import com.rnfc.monolito.usuario.repository.TipoUsuarioRepository;
import com.rnfc.monolito.usuario.repository.UsuarioRepository;

@SpringBootTest
@AutoConfigureMockMvc
class SecurityConfigTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private UsuarioRepository usuarioRepository;

    @Autowired
    private TipoUsuarioRepository tipoUsuarioRepository;

    @Autowired
    private JugadorRepository jugadorRepository;

    @Autowired
    private PasswordEncoder passwordEncoder;

    @Test
    void listarJugadoresSinSesionEsPublico() throws Exception {
        mockMvc.perform(get("/api/jugadores"))
                .andExpect(status().isOk());
    }

    @Test
    void listarEstadisticasEsPublicoEnAmbasRutas() throws Exception {
        mockMvc.perform(get("/api/estadisticas-jugadores"))
                .andExpect(status().isOk());

        mockMvc.perform(get("/api/estadisticas-jugador"))
                .andExpect(status().isOk());
    }

    @Test
    void escrituraDeEstadisticasSigueProtegida() throws Exception {
        mockMvc.perform(post("/api/estadisticas-jugadores")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{}"))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void leerTablasDePosicionesEsPublico() throws Exception {
        mockMvc.perform(get("/api/clasificacionliga"))
                .andExpect(status().isOk());
    }

    @Test
    void escrituraDeTablasDePosicionesSigueProtegida() throws Exception {
        mockMvc.perform(post("/api/clasificacionliga")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{}"))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void seederCreaCuentasEncriptadasYDatosDePrueba() {
        var administrador = usuarioRepository.findByEmail("admin@rnfc.cl");

        assertNotNull(administrador);
        assertTrue(passwordEncoder.matches("admin123", administrador.getPassword()));
        assertTrue(usuarioRepository.existsByEmail("gestor@rnfc.cl"));
        assertTrue(usuarioRepository.existsByEmail("usuario@rnfc.cl"));
        assertEquals(3, tipoUsuarioRepository.count());
        assertEquals(2, jugadorRepository.count());
    }

    @Test
    void preflightDesdeFrontendLocalEsPermitido() throws Exception {
        mockMvc.perform(options("/api/jugadores")
                        .header("Origin", "http://localhost:5173")
                        .header("Access-Control-Request-Method", "GET"))
                .andExpect(status().isOk())
                .andExpect(header().string(
                        "Access-Control-Allow-Origin", "http://localhost:5173"));
    }
}
