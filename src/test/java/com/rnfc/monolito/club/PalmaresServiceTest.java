package com.rnfc.monolito.club;

import java.time.LocalDate;
import java.util.Arrays;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import static org.mockito.ArgumentMatchers.any;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import org.mockito.junit.jupiter.MockitoExtension;

import com.rnfc.monolito.club.model.Club;
import com.rnfc.monolito.club.model.Palmares;
import com.rnfc.monolito.club.repository.ClubRepository;
import com.rnfc.monolito.club.repository.PalmaresRepository;
import com.rnfc.monolito.club.service.PalmaresService;

@ExtendWith(MockitoExtension.class)
public class PalmaresServiceTest {

    @Mock
    private PalmaresRepository palmaresRepository;

    @Mock
    private ClubRepository clubRepository;

    @InjectMocks
    private PalmaresService palmaresService;

    private Palmares palmares;
    private Club club;

    @BeforeEach
    void setUp() {
        club = new Club();
        club.setId_club(1);

        palmares = new Palmares();
        palmares.setId_palmares(1);
        palmares.setNombreTitulo("Copa Libertadores");
        palmares.setAnno(LocalDate.of(1991, 10, 2));
        palmares.setClub(club);
    }

    @Test
    void obtenerLosPalmares_DeberiaRetornarLista() {
        when(palmaresRepository.findAll()).thenReturn(Arrays.asList(palmares));
        List<Palmares> resultado = palmaresService.ObtenerLosPalmares();
        assertNotNull(resultado);
        assertEquals(1, resultado.size());
    }

    @Test
    void agregarPalmares_CuandoDatosSonCorrectos_DeberiaGuardar() {
        when(palmaresRepository.existsByNombreTituloAndAnno("Copa Libertadores", palmares.getAnno())).thenReturn(false);
        when(clubRepository.findById(1)).thenReturn(Optional.of(club));

        palmaresService.AgregarPalmares(palmares);
        verify(palmaresRepository, times(1)).save(palmares);
    }

    @Test
    void agregarPalmares_CuandoTituloYAnnoYaExisten_DeberiaLanzarException() {
        when(palmaresRepository.existsByNombreTituloAndAnno("Copa Libertadores", palmares.getAnno())).thenReturn(true);

        IllegalArgumentException exception = assertThrows(IllegalArgumentException.class, () -> {
            palmaresService.AgregarPalmares(palmares);
        });
        assertEquals("Error: Ya existe un palmares con ese nombre.", exception.getMessage());
        verify(palmaresRepository, never()).save(any(Palmares.class));
    }

    @Test
    void agregarPalmares_CuandoClubNoExiste_DeberiaLanzarException() {
        when(palmaresRepository.existsByNombreTituloAndAnno("Copa Libertadores", palmares.getAnno())).thenReturn(false);
        when(clubRepository.findById(1)).thenReturn(Optional.empty());

        IllegalArgumentException exception = assertThrows(IllegalArgumentException.class, () -> {
            palmaresService.AgregarPalmares(palmares);
        });
        assertEquals("Error: EL Club con Id1no existe", exception.getMessage());
    }

    @Test
    void actualizarPalmares_CuandoIdNoExiste_DeberiaLanzarException() {
        when(palmaresRepository.existsById(99)).thenReturn(false);

        IllegalArgumentException exception = assertThrows(IllegalArgumentException.class, () -> {
            palmaresService.ActualizarPalmares(99, palmares);
        });
        assertEquals("Error: Ya existe un palmares con ese nombre.", exception.getMessage());
    }

    @Test
    void eliminarPalmares_CuandoExiste_DeberiaEliminar() {
        when(palmaresRepository.existsById(1)).thenReturn(true);
        palmaresService.EliminarPalmares(1);
        verify(palmaresRepository, times(1)).deleteById(1);
    }
}