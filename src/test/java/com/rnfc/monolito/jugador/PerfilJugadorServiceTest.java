package com.rnfc.monolito.jugador;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.when;

import java.util.List;
import java.util.Optional;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import com.rnfc.monolito.jugador.model.PerfilJugador;
import com.rnfc.monolito.jugador.model.TrayectoriaJugador;
import com.rnfc.monolito.jugador.repository.PerfilJugadorRepository;
import com.rnfc.monolito.jugador.repository.TrayectoriaJugadorRepository;
import com.rnfc.monolito.jugador.service.PerfilJugadorService;

@ExtendWith(MockitoExtension.class)
class PerfilJugadorServiceTest {

    @Mock
    private PerfilJugadorRepository perfilJugadorRepository;

    @Mock
    private TrayectoriaJugadorRepository trayectoriaJugadorRepository;

    @InjectMocks
    private PerfilJugadorService perfilJugadorService;

    @Test
    void obtenerPerfil_CuandoExiste_DeberiaRetornarPerfilYTrayectoria() {
        PerfilJugador perfil = new PerfilJugador();
        perfil.setFotoLicencia("CC BY 4.0");
        TrayectoriaJugador paso = new TrayectoriaJugador();
        paso.setClub("Cobreloa");
        when(perfilJugadorRepository.findByJugador_IdJugador(7)).thenReturn(Optional.of(perfil));
        when(trayectoriaJugadorRepository.findByJugador_IdJugadorOrderByOrdenAsc(7)).thenReturn(List.of(paso));

        PerfilJugadorService.PerfilConTrayectoria resultado = perfilJugadorService.obtenerPerfil(7);

        assertSame(perfil, resultado.perfil());
        assertEquals(1, resultado.trayectoria().size());
        assertEquals("Cobreloa", resultado.trayectoria().get(0).getClub());
    }

    @Test
    void obtenerPerfil_CuandoNoExiste_DeberiaLanzarIllegalArgumentException() {
        when(perfilJugadorRepository.findByJugador_IdJugador(99)).thenReturn(Optional.empty());

        IllegalArgumentException error =
                assertThrows(IllegalArgumentException.class, () -> perfilJugadorService.obtenerPerfil(99));

        assertEquals("Error: El jugador con ID 99 no tiene perfil registrado.", error.getMessage());
    }
}
