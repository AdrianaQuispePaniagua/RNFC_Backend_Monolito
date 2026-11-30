package com.rnfc.monolito.jugador;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.util.Arrays;
import java.util.List;
import java.util.Optional;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.web.server.ResponseStatusException;

import com.rnfc.monolito.club.service.ClubService;
import com.rnfc.monolito.geo.service.NacionalidadService;
import com.rnfc.monolito.jugador.model.Jugador;
import com.rnfc.monolito.jugador.model.PerfilJugador;
import com.rnfc.monolito.jugador.model.TrayectoriaJugador;
import com.rnfc.monolito.jugador.repository.JugadorRepository;
import com.rnfc.monolito.jugador.repository.PerfilJugadorRepository;
import com.rnfc.monolito.jugador.repository.TrayectoriaJugadorRepository;
import com.rnfc.monolito.jugador.service.JugadorService;

@ExtendWith(MockitoExtension.class)
public class JugadorServiceTest {
    @Mock
    private JugadorRepository jugadorRepository;

    @Mock
    private NacionalidadService nacionalidadService;

    @Mock
    private ClubService clubService;

    @Mock
    private PerfilJugadorRepository perfilJugadorRepository;

    @Mock
    private TrayectoriaJugadorRepository trayectoriaJugadorRepository;

    @InjectMocks
    private JugadorService jugadorService;

    private Jugador alexis;

    @BeforeEach
    void setUp() {
        alexis = new Jugador();
        alexis.setIdJugador(1);
        alexis.setpNombre("Alexis");
        alexis.setpApellido("Sánchez");
        alexis.setIdNacionalidad(3);
        alexis.setIdClubActual(4);
    }

    @Test
    void guardarJugador_CuandoTodoEsValido_DeberiaGuardar() {
        when(jugadorRepository.existsByPNombreAndPApellido("Alexis", "Sánchez")).thenReturn(false);
        when(nacionalidadService.nacionalidadExiste(3)).thenReturn(true);
        when(clubService.clubExiste(4)).thenReturn(true);

        jugadorService.guardarJugador(alexis);

        verify(jugadorRepository, times(1)).save(alexis);
    }

    @Test
    void guardarJugador_CuandoYaExisteNombreYApellido_DeberiaLanzarIllegalArgumentException() {
        when(jugadorRepository.existsByPNombreAndPApellido("Alexis", "Sánchez")).thenReturn(true);

        IllegalArgumentException exception = assertThrows(IllegalArgumentException.class, () -> {
            jugadorService.guardarJugador(alexis);
        });

        assertEquals("Error: Ya existe un jugador registrado con ese nombre y apellido.", exception.getMessage());
        verify(jugadorRepository, never()).save(any(Jugador.class));
    }

    @Test
    void guardarJugador_CuandoNacionalidadNoExiste_DeberiaLanzarIllegalArgumentException() {
        when(jugadorRepository.existsByPNombreAndPApellido("Alexis", "Sánchez")).thenReturn(false);
        when(nacionalidadService.nacionalidadExiste(3)).thenReturn(false);

        IllegalArgumentException exception = assertThrows(IllegalArgumentException.class, () -> {
            jugadorService.guardarJugador(alexis);
        });

        assertEquals("Error: La nacionalidad con ID 3 no existe en el sistema geográfico.", exception.getMessage());
        verify(jugadorRepository, never()).save(any(Jugador.class));
    }

    @Test
    void guardarJugador_CuandoClubNoExiste_DeberiaLanzarIllegalArgumentException() {
        when(jugadorRepository.existsByPNombreAndPApellido("Alexis", "Sánchez")).thenReturn(false);
        when(nacionalidadService.nacionalidadExiste(3)).thenReturn(true);
        when(clubService.clubExiste(4)).thenReturn(false);

        IllegalArgumentException exception = assertThrows(IllegalArgumentException.class, () -> {
            jugadorService.guardarJugador(alexis);
        });

        assertEquals("Error: El club con ID 4 no está registrado en la asociación de clubes.", exception.getMessage());
        verify(jugadorRepository, never()).save(any(Jugador.class));
    }

    @Test
    void listarTodos_DeberiaRetornarLista() {
        when(jugadorRepository.findAll()).thenReturn(Arrays.asList(alexis));

        List<Jugador> resultado = jugadorService.listarTodos();

        assertNotNull(resultado);
        assertEquals(1, resultado.size());
    }

    @Test
    void buscarPorId_CuandoExiste_DeberiaRetornarJugador() {
        when(jugadorRepository.findById(1)).thenReturn(Optional.of(alexis));

        Jugador resultado = jugadorService.buscarPorId(1);

        assertNotNull(resultado);
        assertEquals("Alexis", resultado.getpNombre());
    }

    @Test
    void buscarPorId_CuandoNoExiste_DeberiaLanzarException() {
        when(jugadorRepository.findById(99)).thenReturn(Optional.empty());

        IllegalArgumentException exception = assertThrows(IllegalArgumentException.class, () -> {
            jugadorService.buscarPorId(99);
        });

        assertEquals("Error: El Jugador con ID 99 no existe en los registros.", exception.getMessage());
    }

    @Test
    void eliminarJugador_CuandoExiste_DeberiaEliminarloConSuPerfilYTrayectoria() {
        PerfilJugador perfil = new PerfilJugador();
        List<TrayectoriaJugador> trayectoria = List.of(new TrayectoriaJugador());
        when(jugadorRepository.existsById(1)).thenReturn(true);
        when(trayectoriaJugadorRepository.findByJugador_IdJugadorOrderByOrdenAsc(1)).thenReturn(trayectoria);
        when(perfilJugadorRepository.findByJugador_IdJugador(1)).thenReturn(Optional.of(perfil));

        jugadorService.eliminarJugador(1);

        verify(trayectoriaJugadorRepository).deleteAll(trayectoria);
        verify(perfilJugadorRepository).delete(perfil);
        verify(jugadorRepository, times(1)).deleteById(1);
    }

    @Test
    void eliminarJugador_CuandoNoExiste_DeberiaLanzarException() {
        when(jugadorRepository.existsById(99)).thenReturn(false);

        assertThrows(IllegalArgumentException.class, () -> jugadorService.eliminarJugador(99));
        verify(jugadorRepository, never()).deleteById(anyInt());
    }

    @Test
    void modificarJugador_CuandoTodoEsValido_DeberiaGuardarCambiosSinPerderCreadorNiCodigo() {
        Jugador guardado = new Jugador();
        guardado.setEmailCreador("gestor@rnfc.cl");
        guardado.setCodigo("alexis-sanchez");
        alexis.setEmailCreador("otro@rnfc.cl");
        when(jugadorRepository.findById(1)).thenReturn(Optional.of(guardado));
        when(nacionalidadService.nacionalidadExiste(3)).thenReturn(true);
        when(clubService.clubExiste(4)).thenReturn(true);

        jugadorService.modificarJugador(1, alexis);

        verify(jugadorRepository, times(1)).save(alexis);
        assertEquals(1, alexis.getIdJugador());
        assertEquals("gestor@rnfc.cl", alexis.getEmailCreador());
        assertEquals("alexis-sanchez", alexis.getCodigo());
        assertEquals(guardado.getFechaRegistro(), alexis.getFechaRegistro());
    }

    @Test
    void modificarJugador_CuandoIdNoExiste_DeberiaLanzarIllegalArgumentException() {
        when(jugadorRepository.findById(99)).thenReturn(Optional.empty());

        IllegalArgumentException exception = assertThrows(IllegalArgumentException.class, () -> {
            jugadorService.modificarJugador(99, alexis);
        });

        assertEquals("Error: El jugador con el ID 99 no existe.", exception.getMessage());
        verify(jugadorRepository, never()).save(any(Jugador.class));
    }

    @Test
    void guardarJugador_ConDorsalOcupadoEnElClub_DeberiaQuitarleElNumeroAlAnterior() {
        Jugador anterior = new Jugador();
        anterior.setIdJugador(2);
        anterior.setIdClubActual(4);
        anterior.setDorsal(10);
        alexis.setIdJugador(null);
        alexis.setDorsal(10);
        when(jugadorRepository.existsByPNombreAndPApellido("Alexis", "Sánchez")).thenReturn(false);
        when(nacionalidadService.nacionalidadExiste(3)).thenReturn(true);
        when(clubService.clubExiste(4)).thenReturn(true);
        when(jugadorRepository.findByIdClubActualAndDorsal(4, 10)).thenReturn(List.of(anterior));

        jugadorService.guardarJugador(alexis);

        assertNull(anterior.getDorsal());
        assertEquals(10, alexis.getDorsal());
        verify(jugadorRepository).saveAll(List.of(anterior));
        verify(jugadorRepository).save(alexis);
    }

    @Test
    void modificarJugador_ConSuMismoDorsal_NoSeLoQuita() {
        Jugador guardado = new Jugador();
        guardado.setIdJugador(1);
        guardado.setIdClubActual(4);
        guardado.setDorsal(10);
        alexis.setDorsal(10);
        when(jugadorRepository.findById(1)).thenReturn(Optional.of(guardado));
        when(nacionalidadService.nacionalidadExiste(3)).thenReturn(true);
        when(clubService.clubExiste(4)).thenReturn(true);
        when(jugadorRepository.findByIdClubActualAndDorsal(4, 10)).thenReturn(List.of(guardado));

        jugadorService.modificarJugador(1, alexis);

        assertEquals(10, guardado.getDorsal());
        verify(jugadorRepository, never()).saveAll(any());
        verify(jugadorRepository).save(alexis);
    }

    @Test
    void guardarJugador_ConDorsalFueraDeRango_DeberiaRechazarlo() {
        alexis.setDorsal(100);
        when(jugadorRepository.existsByPNombreAndPApellido("Alexis", "Sánchez")).thenReturn(false);
        when(nacionalidadService.nacionalidadExiste(3)).thenReturn(true);
        when(clubService.clubExiste(4)).thenReturn(true);

        ResponseStatusException error = assertThrows(ResponseStatusException.class,
                () -> jugadorService.guardarJugador(alexis));

        assertEquals(HttpStatus.BAD_REQUEST, error.getStatusCode());
        verify(jugadorRepository, never()).save(any(Jugador.class));
    }

    @Test
    void verificarQuePuedeEditar_GestorSoloEditaLosQueCreo() {
        alexis.setEmailCreador("gestor@rnfc.cl");
        when(jugadorRepository.findById(1)).thenReturn(Optional.of(alexis));

        jugadorService.verificarQuePuedeEditar(1, sesion("gestor@rnfc.cl", "ROL_GESTOR"));
        assertThrows(AccessDeniedException.class,
                () -> jugadorService.verificarQuePuedeEditar(1, sesion("gestor2@rnfc.cl", "ROL_GESTOR")));
        // El administrador puede editar cualquiera
        jugadorService.verificarQuePuedeEditar(1, sesion("admin@rnfc.cl", "ROL_ADM"));
    }

    private static UsernamePasswordAuthenticationToken sesion(String email, String rol) {
        return new UsernamePasswordAuthenticationToken(email, null, List.of(new SimpleGrantedAuthority(rol)));
    }

    @Test
    void jugadorExiste_DeberiaRetornarTrueOFalse() {
        when(jugadorRepository.existsById(1)).thenReturn(true);
        when(jugadorRepository.existsById(99)).thenReturn(false);

        assertTrue(jugadorService.jugadorExiste(1));
        assertFalse(jugadorService.jugadorExiste(99));
    }
}
