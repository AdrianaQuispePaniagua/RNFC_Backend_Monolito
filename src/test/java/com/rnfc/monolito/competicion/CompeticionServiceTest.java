package com.rnfc.monolito.competicion;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

import java.time.LocalDate;
import java.util.Arrays;
import java.util.List;
import java.util.Optional;

import com.rnfc.monolito.competicion.model.Competicion;
import com.rnfc.monolito.competicion.repository.CompeticionRepository;
import com.rnfc.monolito.competicion.service.CompeticionService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
public class CompeticionServiceTest {
    @Mock
    private CompeticionRepository competicionRepository;

    @InjectMocks
    private CompeticionService competicionService;
    private Competicion champions;

    @BeforeEach
    void setUp() {
        champions = new Competicion();
        champions.setIdCompeticion(1);
        champions.setNombreCompeticion("Champions League");
        champions.setAnnoTemporada(2026);
        champions.setFechaInicio(LocalDate.of(2026, 9, 15));
        champions.setFechaTermino(LocalDate.of(2027, 5, 30));
    }

    // --- Pruebas para guardarCompeticion ---

    @Test
    void guardarCompeticion_CuandoDatosSonCorrectos_DeberiaGuardar() {
        // Arrange
        when(competicionRepository.existsByNombreCompeticionAndAnnoTemporada("Champions League", 2026))
                .thenReturn(false);

        // Act
        competicionService.guardarCompeticion(champions);

        // Assert
        verify(competicionRepository, times(1)).save(champions);
    }

    @Test
    void guardarCompeticion_CuandoFechaInicioEsPosteriorAlTermino_DeberiaLanzarException() {
        // Arrange: Ponemos una fecha de inicio que supera a la de término
        champions.setFechaInicio(LocalDate.of(2027, 6, 1));

        // Act & Assert
        IllegalArgumentException exception = assertThrows(IllegalArgumentException.class, () -> {
            competicionService.guardarCompeticion(champions);
        });

        assertEquals("Error: La fecha de inicio no puede ser posterior a la fecha de termino", exception.getMessage());
        verify(competicionRepository, never()).save(any(Competicion.class));
    }

    @Test
    void guardarCompeticion_CuandoYaExisteMismoNombreYTemporada_DeberiaLanzarException() {
        // Arrange
        when(competicionRepository.existsByNombreCompeticionAndAnnoTemporada("Champions League", 2026))
                .thenReturn(true);

        // Act & Assert
        IllegalArgumentException exception = assertThrows(IllegalArgumentException.class, () -> {
            competicionService.guardarCompeticion(champions);
        });

        assertEquals("Error: Ya existe esta competicion para la temporada indicada.", exception.getMessage());
        verify(competicionRepository, never()).save(any(Competicion.class));
    }

    // --- Pruebas para listarTodos ---

    @Test
    void listarTodos_DeberiaRetornarLista() {
        // Arrange
        when(competicionRepository.findAll()).thenReturn(Arrays.asList(champions));

        // Act
        List<Competicion> resultado = competicionService.listarTodos();

        // Assert
        assertNotNull(resultado);
        assertEquals(1, resultado.size());
        verify(competicionRepository, times(1)).findAll();
    }

    // --- Pruebas para buscarPorId ---

    @Test
    void buscarPorId_CuandoExiste_DeberiaRetornarCompeticion() {
        // Arrange
        when(competicionRepository.findById(1)).thenReturn(Optional.of(champions));

        // Act
        Competicion resultado = competicionService.buscarPorId(1);

        // Assert
        assertNotNull(resultado);
        assertEquals("Champions League", resultado.getNombreCompeticion());
    }

    @Test
    void buscarPorId_CuandoNoExiste_DeberiaLanzarException() {
        // Arrange
        when(competicionRepository.findById(99)).thenReturn(Optional.empty());

        // Act & Assert
        IllegalArgumentException exception = assertThrows(IllegalArgumentException.class, () -> {
            competicionService.buscarPorId(99);
        });

        assertEquals("La Competicion con ID 99 no existe", exception.getMessage());
    }

    // --- Pruebas para listarPorAnno ---

    @Test
    void listarPorAnno_DeberiaFiltrarPorTemporada() {
        // Arrange
        when(competicionRepository.findByAnnoTemporada(2026)).thenReturn(Arrays.asList(champions));

        // Act
        List<Competicion> resultado = competicionService.listarPorAnno(2026);

        // Assert
        assertNotNull(resultado);
        assertEquals(1, resultado.size());
        verify(competicionRepository, times(1)).findByAnnoTemporada(2026);
    }

    // --- Pruebas para listarPorTipo ---

    @Test
    void listarPorTipo_DeberiaFiltrarPorIdTipoCompeticion() {
        // Arrange
        when(competicionRepository.findByTipoCompeticion_IdTipoCompeticion(2)).thenReturn(Arrays.asList(champions));

        // Act
        List<Competicion> resultado = competicionService.listarPorTipo(2);

        // Assert
        assertNotNull(resultado);
        assertEquals(1, resultado.size());
        verify(competicionRepository, times(1)).findByTipoCompeticion_IdTipoCompeticion(2);
    }

    // --- Pruebas para modificarCompeticion ---

    @Test
    void modificarCompeticion_CuandoTodoEsCorrecto_DeberiaGuardarCambios() {
        // Arrange
        when(competicionRepository.existsById(1)).thenReturn(true);

        // Act
        competicionService.modificarCompeticion(1, champions);

        // Assert
        verify(competicionRepository, times(1)).save(champions);
        assertEquals(1, champions.getIdCompeticion()); // Asegura que asignó el ID correcto
    }

    @Test
    void modificarCompeticion_CuandoIdNoExiste_DeberiaLanzarException() {
        // Arrange
        when(competicionRepository.existsById(99)).thenReturn(false);

        // Act & Assert
        IllegalArgumentException exception = assertThrows(IllegalArgumentException.class, () -> {
            competicionService.modificarCompeticion(99, champions);
        });

        assertEquals("Error: La competicion con ID 99 no existe.", exception.getMessage());
        verify(competicionRepository, never()).save(any(Competicion.class));
    }

    @Test
    void modificarCompeticion_CuandoFechaEsInvalida_DeberiaLanzarException() {
        // Arrange
        when(competicionRepository.existsById(1)).thenReturn(true);
        champions.setFechaInicio(LocalDate.of(2027, 6, 1)); // Fecha errónea

        // Act & Assert
        IllegalArgumentException exception = assertThrows(IllegalArgumentException.class, () -> {
            competicionService.modificarCompeticion(1, champions);
        });

        assertEquals("Error: La fecha de inicio no puede ser posterior a la fecha de termino", exception.getMessage());
        verify(competicionRepository, never()).save(any(Competicion.class));
    }

    // --- Pruebas para eliminarCompeticion ---

    @Test
    void eliminarCompeticion_CuandoExiste_DeberiaEliminar() {
        // Arrange
        when(competicionRepository.existsById(1)).thenReturn(true);

        // Act
        competicionService.eliminarCompeticion(1);

        // Assert
        verify(competicionRepository, times(1)).deleteById(1);
    }

    @Test
    void eliminarCompeticion_CuandoNoExiste_DeberiaLanzarException() {
        // Arrange
        when(competicionRepository.existsById(99)).thenReturn(false);

        // Act & Assert
        assertThrows(IllegalArgumentException.class, () -> competicionService.eliminarCompeticion(99));
        verify(competicionRepository, never()).deleteById(anyInt());
    }

    // --- Pruebas para competicionExiste ---

    @Test
    void competicionExiste_DeberiaRetornarTrueOFalse() {
        // Arrange
        when(competicionRepository.existsById(1)).thenReturn(true);
        when(competicionRepository.existsById(99)).thenReturn(false);

        // Act & Assert
        assertTrue(competicionService.competicionExiste(1));
        assertFalse(competicionService.competicionExiste(99));
    }
}
