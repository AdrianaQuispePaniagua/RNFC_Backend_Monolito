package com.rnfc.monolito.usuario;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.request.MockHttpServletRequestBuilder;
import org.springframework.transaction.annotation.Transactional;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.rnfc.monolito.jugador.model.Jugador;
import com.rnfc.monolito.jugador.repository.JugadorRepository;
import com.rnfc.monolito.usuario.model.TipoUsuario;
import com.rnfc.monolito.usuario.repository.TipoUsuarioRepository;
import com.rnfc.monolito.usuario.repository.UsuarioRepository;

/**
 * Cuentas de la app contra el backend: registro, login, /me, edición y borrado, con quién puede
 * hacer cada cosa.
 */
@SpringBootTest
@AutoConfigureMockMvc
@Transactional
class UsuarioCuentasIntegrationTest {

    @Autowired
    private MockMvc mockMvc;
    @Autowired
    private ObjectMapper objectMapper;
    @Autowired
    private UsuarioRepository usuarioRepository;
    @Autowired
    private TipoUsuarioRepository tipoUsuarioRepository;
    @Autowired
    private JugadorRepository jugadorRepository;

    @Test
    void registroPublicoQuedaComoUsuarioComunAunquePidaOtroRol() throws Exception {
        int idAdmin = idTipo("ADMINISTRADOR");

        mockMvc.perform(post("/api/usuarios").contentType(MediaType.APPLICATION_JSON).content("""
                        {"primerNombre":"Ana","primerApellido":"Pérez","email":"Ana.Perez@rnfc.cl",
                         "password":"clave1234","idTipoUsuario":{"idTipoUsuario":%d}}
                        """.formatted(idAdmin)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.email").value("ana.perez@rnfc.cl"))
                .andExpect(jsonPath("$.idTipoUsuario.nombre").value("USUARIO COMUN"))
                .andExpect(jsonPath("$.password").doesNotExist());

        // Correo repetido y contraseña corta
        mockMvc.perform(post("/api/usuarios").contentType(MediaType.APPLICATION_JSON).content("""
                        {"primerNombre":"Ana","primerApellido":"Pérez","email":"ana.perez@rnfc.cl","password":"clave1234"}
                        """))
                .andExpect(status().isConflict());
        mockMvc.perform(post("/api/usuarios").contentType(MediaType.APPLICATION_JSON).content("""
                        {"primerNombre":"Luis","primerApellido":"Soto","email":"luis@rnfc.cl","password":"corta"}
                        """))
                .andExpect(status().isBadRequest());
    }

    @Test
    void loginConClaveIncorrectaResponde401() throws Exception {
        mockMvc.perform(post("/api/usuarios/login").contentType(MediaType.APPLICATION_JSON)
                        .content("{\"email\":\"admin@rnfc.cl\",\"password\":\"otraclave\"}"))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void cadaUsuarioVeYEditaSoloSuCuenta() throws Exception {
        String usuario = token("usuario@rnfc.cl", "usuario123");
        int idUsuario = usuarioRepository.findByEmail("usuario@rnfc.cl").getIdUsuario();
        int idGestor = usuarioRepository.findByEmail("gestor@rnfc.cl").getIdUsuario();

        mockMvc.perform(conSesion(get("/api/usuarios/me"), usuario))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.email").value("usuario@rnfc.cl"));
        mockMvc.perform(get("/api/usuarios/me")).andExpect(status().isUnauthorized());

        // No puede editar a otro ni subirse de rol
        mockMvc.perform(conSesion(put("/api/usuarios/" + idGestor), usuario).content(cuenta("gestor@rnfc.cl", null)))
                .andExpect(status().isForbidden());
        mockMvc.perform(conSesion(put("/api/usuarios/" + idUsuario), usuario)
                        .content(cuenta("usuario@rnfc.cl", idTipo("ADMINISTRADOR"))))
                .andExpect(status().isForbidden());

        // Sí puede editar sus datos, y recibe un token nuevo
        mockMvc.perform(conSesion(put("/api/usuarios/" + idUsuario), usuario).content(cuenta("usuario@rnfc.cl", null)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.usuario.primerNombre").value("Nombre"))
                .andExpect(jsonPath("$.token").isNotEmpty());
    }

    @Test
    void siElGestorCambiaSuCorreoConservaSusJugadores() throws Exception {
        String gestor = token("gestor@rnfc.cl", "gestor123");
        int idGestor = usuarioRepository.findByEmail("gestor@rnfc.cl").getIdUsuario();
        Jugador jugador = jugadorRepository.findAll().get(0);
        jugador.setEmailCreador("gestor@rnfc.cl");
        jugadorRepository.saveAndFlush(jugador);

        String respuesta = mockMvc.perform(conSesion(put("/api/usuarios/" + idGestor), gestor)
                        .content(cuenta("camila@rnfc.cl", null)))
                .andExpect(status().isOk())
                .andReturn().getResponse().getContentAsString();

        String tokenNuevo = objectMapper.readTree(respuesta).path("token").asText();
        mockMvc.perform(conSesion(get("/api/jugadores/mios"), tokenNuevo))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].emailCreador").value("camila@rnfc.cl"));
    }

    @Test
    void adminCambiaRolesYBorraCuentasPeroNoLaSuya() throws Exception {
        String admin = token("admin@rnfc.cl", "admin123");
        int idAdmin = usuarioRepository.findByEmail("admin@rnfc.cl").getIdUsuario();
        int idUsuario = usuarioRepository.findByEmail("usuario@rnfc.cl").getIdUsuario();

        mockMvc.perform(conSesion(put("/api/usuarios/" + idUsuario), admin)
                        .content(cuenta("usuario@rnfc.cl", idTipo("GESTOR DEPORTIVO"))))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.usuario.idTipoUsuario.nombre").value("GESTOR DEPORTIVO"))
                // Editó a otro: no hay token nuevo
                .andExpect(jsonPath("$.token").doesNotExist());

        mockMvc.perform(conSesion(delete("/api/usuarios/" + idAdmin), admin)).andExpect(status().isBadRequest());
        mockMvc.perform(conSesion(delete("/api/usuarios/" + idUsuario), admin)).andExpect(status().isOk());
        assertFalse(usuarioRepository.existsByEmail("usuario@rnfc.cl"));
    }

    @Test
    void soloElAdminCambiaLosTiposDeUsuario() throws Exception {
        int idComun = idTipo("USUARIO COMUN");
        String cuerpo = "{\"nombre\":\"ADMINISTRADOR 2\"}";

        mockMvc.perform(put("/api/usuariotipo/" + idComun).contentType(MediaType.APPLICATION_JSON).content(cuerpo))
                .andExpect(status().isForbidden());
        mockMvc.perform(conSesion(put("/api/usuariotipo/" + idComun), token("gestor@rnfc.cl", "gestor123"))
                        .content(cuerpo))
                .andExpect(status().isForbidden());
        assertEquals("USUARIO COMUN", tipoUsuarioRepository.findById(idComun).orElseThrow().getNombre());
        // Leerlos sigue siendo público
        mockMvc.perform(get("/api/usuariotipo")).andExpect(status().isOk());
    }

    @Test
    void elTokenDuraOchoHoras() throws Exception {
        JsonNode cuerpo = login("usuario@rnfc.cl", "usuario123");
        String[] partes = cuerpo.path("token").asText().split("\\.");
        JsonNode payload = objectMapper.readTree(java.util.Base64.getUrlDecoder().decode(partes[1]));
        assertEquals(8 * 3600, payload.path("exp").asLong() - payload.path("iat").asLong());
        assertNotNull(cuerpo.path("usuario").path("idUsuario"));
        assertTrue(cuerpo.path("usuario").path("password").isMissingNode());
    }

    // Cuerpo de PUT /api/usuarios/{id}; idTipo null = sin cambio de rol
    private static String cuenta(String email, Integer idTipo) {
        return """
                {"primerNombre":"Nombre","primerApellido":"Apellido","email":"%s"%s}
                """.formatted(email, idTipo == null ? "" : ",\"idTipoUsuario\":{\"idTipoUsuario\":" + idTipo + "}");
    }

    private int idTipo(String nombre) {
        return tipoUsuarioRepository.findAll().stream()
                .filter(tipo -> nombre.equals(tipo.getNombre()))
                .map(TipoUsuario::getIdTipoUsuario)
                .findFirst()
                .orElseThrow();
    }

    private JsonNode login(String email, String password) throws Exception {
        String respuesta = mockMvc.perform(post("/api/usuarios/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"email\":\"" + email + "\",\"password\":\"" + password + "\"}"))
                .andExpect(status().isOk())
                .andReturn().getResponse().getContentAsString();
        return objectMapper.readTree(respuesta);
    }

    private String token(String email, String password) throws Exception {
        return login(email, password).path("token").asText();
    }

    private static MockHttpServletRequestBuilder conSesion(MockHttpServletRequestBuilder peticion, String token) {
        return peticion.header(HttpHeaders.AUTHORIZATION, "Bearer " + token).contentType(MediaType.APPLICATION_JSON);
    }
}
