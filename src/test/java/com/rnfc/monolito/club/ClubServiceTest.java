package com.rnfc.monolito.club;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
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

import com.rnfc.monolito.club.model.Club;
import com.rnfc.monolito.club.repository.ClubRepository;
import com.rnfc.monolito.club.service.ClubService;
import com.rnfc.monolito.coach.service.EntrenadorService;
import com.rnfc.monolito.geo.service.CiudadService;

@ExtendWith(MockitoExtension.class)
public class ClubServiceTest {

    @Mock
    private ClubRepository clubRepository;

    @Mock
    private CiudadService ciudadService;

    @Mock
    private EntrenadorService entrenadorService;

    @InjectMocks
    private ClubService clubService;

    private Club club;

    @BeforeEach
    void setUp() {
        club = new Club();
        club.setId_club(1);
        club.setNombre("Colo Colo");
        club.setId_ciudad(10);
        club.setId_entrenador(5);
    }

    @Test
    void obtenerClubes_DeberiaRetornarLista() {
        when(clubRepository.findAll()).thenReturn(Arrays.asList(club));
        List<Club> resultado = clubService.ObtenerClubes();
        assertNotNull(resultado);
        assertEquals(1, resultado.size());
    }

    @Test
    void obtenerClub_CuandoExiste_DeberiaRetornarClub() {
        when(clubRepository.findById(1)).thenReturn(Optional.of(club));
        Club resultado = clubService.ObtenerClub(1);
        assertNotNull(resultado);
        assertEquals("Colo Colo", resultado.getNombre());
    }

    @Test
    void agregarClub_CuandoDatosSonCorrectos_DeberiaGuardar() {
        when(clubRepository.existsByNombre("Colo Colo")).thenReturn(false);
        when(ciudadService.ciudadExiste(10)).thenReturn(true);
        when(entrenadorService.entrenadorExiste(5)).thenReturn(true);

        clubService.AgregarClub(club);
        verify(clubRepository, times(1)).save(club);
    }

    @Test
    void agregarClub_CuandoNombreYaExiste_DeberiaLanzarException() {
        when(clubRepository.existsByNombre("Colo Colo")).thenReturn(true);
        IllegalArgumentException exception = assertThrows(IllegalArgumentException.class, () -> {
            clubService.AgregarClub(club);
        });
        assertEquals("Error: Ya existe un club con ese nombre.", exception.getMessage());
        verify(clubRepository, never()).save(any(Club.class));
    }

    @Test
    void agregarClub_CuandoCiudadNoExiste_DeberiaLanzarException() {
        when(clubRepository.existsByNombre("Colo Colo")).thenReturn(false);
        when(ciudadService.ciudadExiste(10)).thenReturn(false);

        IllegalArgumentException exception = assertThrows(IllegalArgumentException.class, () -> {
            clubService.AgregarClub(club);
        });
        assertEquals("Error: La ciudad con ID 10 no existe en el sistema geográfico.", exception.getMessage());
        verify(clubRepository, never()).save(any(Club.class));
    }

    @Test
    void agregarClub_CuandoEntrenadorNoExiste_DeberiaLanzarException() {
        when(clubRepository.existsByNombre("Colo Colo")).thenReturn(false);
        when(ciudadService.ciudadExiste(10)).thenReturn(true);
        when(entrenadorService.entrenadorExiste(5)).thenReturn(false);

        IllegalArgumentException exception = assertThrows(IllegalArgumentException.class, () -> {
            clubService.AgregarClub(club);
        });
        assertEquals("Error: El entrenador con ID 5 no existe en el sistema Entrenadores.", exception.getMessage());
        verify(clubRepository, never()).save(any(Club.class));
    }

    @Test
    void actualizarClub_CuandoIdNoExiste_DeberiaLanzarException() {
        when(clubRepository.existsById(99)).thenReturn(false);
        IllegalArgumentException exception = assertThrows(IllegalArgumentException.class, () -> {
            clubService.ActualizarClub(99, club);
        });
        assertEquals("Error: El club con ID 99 no existe.", exception.getMessage());
    }

    @Test
    void eliminarClub_CuandoExiste_DeberiaEliminar() {
        when(clubRepository.existsById(1)).thenReturn(true);
        clubService.EliminarClub(1);
        verify(clubRepository, times(1)).deleteById(1);
    }
}
