package com.rnfc.monolito.jugador;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyList;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.util.List;
import java.util.Optional;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import com.rnfc.monolito.jugador.model.Jugador;
import com.rnfc.monolito.jugador.model.PerfilJugador;
import com.rnfc.monolito.jugador.model.TrayectoriaJugador;
import com.rnfc.monolito.jugador.repository.JugadorRepository;
import com.rnfc.monolito.jugador.repository.PerfilJugadorRepository;
import com.rnfc.monolito.jugador.repository.TrayectoriaJugadorRepository;
import com.rnfc.monolito.jugador.service.PerfilJugadorService;
import com.rnfc.monolito.jugador.service.PerfilJugadorService.DatosPaso;
import com.rnfc.monolito.jugador.service.PerfilJugadorService.DatosPerfil;
import com.rnfc.monolito.jugador.service.PerfilJugadorService.PerfilConTrayectoria;

@ExtendWith(MockitoExtension.class)
class PerfilJugadorServiceTest {

    @Mock
    private PerfilJugadorRepository perfilJugadorRepository;

    @Mock
    private TrayectoriaJugadorRepository trayectoriaJugadorRepository;

    @Mock
    private JugadorRepository jugadorRepository;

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

    @Test
    void guardarPerfil_CuandoNoTienePerfil_DeberiaCrearloConSuTrayectoria() {
        Jugador jugador = new Jugador();
        jugador.setIdJugador(7);
        when(jugadorRepository.findById(7)).thenReturn(Optional.of(jugador));
        when(perfilJugadorRepository.findByJugador_IdJugador(7)).thenReturn(Optional.empty());
        when(perfilJugadorRepository.save(any(PerfilJugador.class))).thenAnswer(invocacion -> invocacion.getArgument(0));
        when(trayectoriaJugadorRepository.findByJugador_IdJugadorOrderByOrdenAsc(7)).thenReturn(List.of());
        when(trayectoriaJugadorRepository.saveAll(anyList())).thenAnswer(invocacion -> invocacion.getArgument(0));

        DatosPerfil datos = new DatosPerfil("  Juan Pablo Pérez  ", "", "Talca, Chile", 75, "Volante", null, 12,
                "Resumen", "https://example.org/foto.jpg", "Autor", "CC BY 4.0", null,
                List.of(new DatosPaso("Rangers", 2018, 2021, false, false),
                        new DatosPaso("Colo-Colo", 2022, 2024, true, true)));

        PerfilConTrayectoria resultado = perfilJugadorService.guardarPerfil(7, datos);

        PerfilJugador perfil = resultado.perfil();
        assertSame(jugador, perfil.getJugador());
        assertEquals("Juan Pablo Pérez", perfil.getNombreCompleto());
        assertNull(perfil.getApodo());
        assertEquals(75, perfil.getPesoKg());
        assertEquals(PerfilJugadorService.FUENTE_GESTOR, perfil.getFuente());
        assertEquals(2, resultado.trayectoria().size());
        assertEquals(1, resultado.trayectoria().get(1).getOrden());
        // El club actual no lleva año de término
        assertNull(resultado.trayectoria().get(1).getAnioHasta());
        assertTrue(resultado.trayectoria().get(1).getPrestamo());
    }

    @Test
    void guardarPerfil_CuandoCambiaLaFoto_DeberiaBorrarLaMiniaturaAnterior() {
        Jugador jugador = new Jugador();
        PerfilJugador perfil = new PerfilJugador();
        perfil.setFotoUrl("https://upload.wikimedia.org/vieja.jpg");
        perfil.setFotoMiniaturaUrl("https://upload.wikimedia.org/vieja-mini.jpg");
        perfil.setFotoPagina("https://commons.wikimedia.org/wiki/File:Vieja.jpg");
        perfil.setWikipediaUrl("https://es.wikipedia.org/wiki/Jugador");
        List<TrayectoriaJugador> anterior = List.of(new TrayectoriaJugador());
        when(jugadorRepository.findById(7)).thenReturn(Optional.of(jugador));
        when(perfilJugadorRepository.findByJugador_IdJugador(7)).thenReturn(Optional.of(perfil));
        when(perfilJugadorRepository.save(perfil)).thenReturn(perfil);
        when(trayectoriaJugadorRepository.findByJugador_IdJugadorOrderByOrdenAsc(7)).thenReturn(anterior);
        when(trayectoriaJugadorRepository.saveAll(anyList())).thenReturn(List.of());

        perfilJugadorService.guardarPerfil(7, new DatosPerfil(null, null, null, null, null, null, null, null,
                "https://example.org/nueva.jpg", null, null, null, null));

        assertEquals("https://example.org/nueva.jpg", perfil.getFotoUrl());
        assertNull(perfil.getFotoMiniaturaUrl());
        assertNull(perfil.getFotoPagina());
        // Lo que no viene del formulario se conserva
        assertEquals("https://es.wikipedia.org/wiki/Jugador", perfil.getWikipediaUrl());
        verify(trayectoriaJugadorRepository).deleteAll(anterior);
    }

    @Test
    void guardarPerfil_CuandoElJugadorNoExiste_DeberiaLanzarIllegalArgumentException() {
        when(jugadorRepository.findById(99)).thenReturn(Optional.empty());

        assertThrows(IllegalArgumentException.class, () -> perfilJugadorService.guardarPerfil(99,
                new DatosPerfil(null, null, null, null, null, null, null, null, null, null, null, null, null)));
        verify(perfilJugadorRepository, never()).save(any());
    }
}
