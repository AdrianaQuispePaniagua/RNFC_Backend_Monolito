package com.rnfc.monolito.competicion;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

import java.util.Arrays;
import java.util.List;
import java.util.Optional;

import com.rnfc.monolito.competicion.model.TipoCompeticion;
import com.rnfc.monolito.competicion.repository.TipoCompeticionRepository;
import com.rnfc.monolito.competicion.service.TipoCompeticionService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
public class TipoCompeticionServiceTest {
    @Mock
    private TipoCompeticionRepository tipoCompeticionRepository;

    @InjectMocks
    private TipoCompeticionService tipoCompeticionService;

    private TipoCompeticion liga;

    @BeforeEach
    void setUp() {
        liga = new TipoCompeticion();
        liga.setIdTipoCompeticion(1);
        liga.setNombreTipoCompeticion("Liga Regular");
    }

    // --- Pruebas para guardarTipoCompeticion ---

    @Test
    void guardarTipoCompeticion_CuandoNoExiste_DeberiaGuardarYRetornarTrue() {
        // Arrange
        when(tipoCompeticionRepository.existsByNombreTipoCompeticion("Liga Regular")).thenReturn(false);

        // Act
        boolean resultado = tipoCompeticionService.guardarTipoCompeticion(liga);

        // Assert
        assertTrue(resultado);
        verify(tipoCompeticionRepository, times(1)).save(liga);
    }

    @Test
    void guardarTipoCompeticion_CuandoYaExisteNombre_DeberiaRetornarFalse() {
        // Arrange
        when(tipoCompeticionRepository.existsByNombreTipoCompeticion("Liga Regular")).thenReturn(true);

        // Act
        boolean resultado = tipoCompeticionService.guardarTipoCompeticion(liga);

        // Assert
        assertFalse(resultado);
        verify(tipoCompeticionRepository, never()).save(any(TipoCompeticion.class));
    }

    // --- Pruebas para listarTodos ---

    @Test
    void listarTodos_DeberiaRetornarLista() {
        // Arrange
        when(tipoCompeticionRepository.findAll()).thenReturn(Arrays.asList(liga));

        // Act
        List<TipoCompeticion> resultado = tipoCompeticionService.listarTodos();

        // Assert
        assertNotNull(resultado);
        assertEquals(1, resultado.size());
        verify(tipoCompeticionRepository, times(1)).findAll();
    }

    // --- Pruebas para buscarPorId ---

    @Test
    void buscarPorId_CuandoExiste_DeberiaRetornarObjeto() {
        // Arrange
        when(tipoCompeticionRepository.findById(1)).thenReturn(Optional.of(liga));

        // Act
        TipoCompeticion resultado = tipoCompeticionService.buscarPorId(1);

        // Assert
        assertNotNull(resultado);
        assertEquals("Liga Regular", resultado.getNombreTipoCompeticion());
    }

    @Test
    void buscarPorId_CuandoNoExiste_DeberiaLanzarRuntimeException() {
        // Arrange
        when(tipoCompeticionRepository.findById(99)).thenReturn(Optional.empty());

        // Act & Assert
        RuntimeException exception = assertThrows(RuntimeException.class, () -> {
            tipoCompeticionService.buscarPorId(99);
        });

        assertEquals("El Tipo de Competicion con ID 99 no existe", exception.getMessage());
    }

    // --- Pruebas para modificarTipoCompeticion ---

    @Test
    void modificarTipoCompeticion_CuandoIdExiste_DeberiaActualizarYRetornarTrue() {
        // Arrange
        when(tipoCompeticionRepository.existsById(1)).thenReturn(true);

        // Act
        boolean resultado = tipoCompeticionService.modificarTipoCompeticion(1, liga);

        // Assert
        assertTrue(resultado);
        verify(tipoCompeticionRepository, times(1)).save(liga);
        assertEquals(1, liga.getIdTipoCompeticion());
    }

    @Test
    void modificarTipoCompeticion_CuandoIdNoExiste_DeberiaRetornarFalse() {
        // Arrange
        when(tipoCompeticionRepository.existsById(99)).thenReturn(false);

        // Act
        boolean resultado = tipoCompeticionService.modificarTipoCompeticion(99, liga);

        // Assert
        assertFalse(resultado);
        verify(tipoCompeticionRepository, never()).save(any(TipoCompeticion.class));
    }

    // --- Pruebas para eliminarTipoCompeticion ---

    @Test
    void eliminarTipoCompeticion_CuandoIdExiste_DeberiaEliminarYRetornarTrue() {
        // Arrange
        when(tipoCompeticionRepository.existsById(1)).thenReturn(true);

        // Act
        boolean resultado = tipoCompeticionService.eliminarTipoCompeticion(1);

        // Assert
        assertTrue(resultado);
        verify(tipoCompeticionRepository, times(1)).deleteById(1);
    }

    @Test
    void eliminarTipoCompeticion_CuandoIdNoExiste_DeberiaRetornarFalse() {
        // Arrange
        when(tipoCompeticionRepository.existsById(99)).thenReturn(false);

        // Act
        boolean resultado = tipoCompeticionService.eliminarTipoCompeticion(99);

        // Assert
        assertFalse(resultado);
        verify(tipoCompeticionRepository, never()).deleteById(anyInt());
    }

    @Test
    void eliminarTipoCompeticion_CuandoFallaLaBaseDeDatos_DeberiaCapturarExceptionYRetornarFalse() {
        // Arrange
        when(tipoCompeticionRepository.existsById(1)).thenReturn(true);
        // Forzamos a que el método deleteById lance una excepción genérica para evaluar tu bloque catch
        doThrow(new RuntimeException("Error de BD")).when(tipoCompeticionRepository).deleteById(1);

        // Act
        boolean resultado = tipoCompeticionService.eliminarTipoCompeticion(1);

        // Assert
        assertFalse(resultado);
        verify(tipoCompeticionRepository, times(1)).deleteById(1);
    }
}
