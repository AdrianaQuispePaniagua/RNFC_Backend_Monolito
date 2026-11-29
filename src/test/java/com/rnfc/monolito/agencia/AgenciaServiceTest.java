package com.rnfc.monolito.agencia;

import static org.junit.jupiter.api.Assertions.assertEquals;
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

import com.rnfc.monolito.agencia.model.Agencia;
import com.rnfc.monolito.agencia.repository.AgenciaRepository;
import com.rnfc.monolito.agencia.service.AgenciaService;
import com.rnfc.monolito.geo.service.NacionalidadService;

@ExtendWith(MockitoExtension.class)
public class AgenciaServiceTest {

    @Mock
    private AgenciaRepository agenciaRepository;

    @Mock
    private NacionalidadService nacionalidadService;

    @InjectMocks
    private AgenciaService agenciaService;

    private Agencia agencia;

    @BeforeEach
    void setUp() {
        agencia = new Agencia();
        agencia.setIdAgencia(1);
        agencia.setNombreAgencia("Agencia Elite");
        agencia.setNacionalidad(1);
    }

    @Test
    void listarAgencias_DeberiaRetornarLista() {
        when(agenciaRepository.findAll()).thenReturn(Arrays.asList(agencia));
        List<Agencia> resultado = agenciaService.listarAgencias();
        assertEquals(1, resultado.size());
    }

    @Test
    void crearAgencia_CuandoTodoEsValido_DeberiaGuardar() {
        when(agenciaRepository.existsByNombreAgencia("Agencia Elite")).thenReturn(false);
        when(nacionalidadService.nacionalidadExiste(1)).thenReturn(true);

        agenciaService.crearAgencia(agencia);

        verify(agenciaRepository, times(1)).save(agencia);
    }

    @Test
    void crearAgencia_CuandoNombreExiste_DeberiaLanzarException() {
        when(agenciaRepository.existsByNombreAgencia("Agencia Elite")).thenReturn(true);

        IllegalArgumentException exception = assertThrows(IllegalArgumentException.class, () -> {
            agenciaService.crearAgencia(agencia);
        });
        assertEquals("Error: El nombre de la agencia ya existe.", exception.getMessage());
        verify(agenciaRepository, never()).save(any());
    }

    @Test
    void crearAgencia_CuandoNacionalidadNoValida_DeberiaLanzarException() {
        when(agenciaRepository.existsByNombreAgencia("Agencia Elite")).thenReturn(false);
        when(nacionalidadService.nacionalidadExiste(1)).thenReturn(false);

        IllegalArgumentException exception = assertThrows(IllegalArgumentException.class, () -> {
            agenciaService.crearAgencia(agencia);
        });
        assertEquals("Error: La nacionalidad no existe.", exception.getMessage());
        verify(agenciaRepository, never()).save(any());
    }

    @Test
    void obtenerAgenciaPorId_Existe_DeberiaRetornar() {
        when(agenciaRepository.findById(1)).thenReturn(Optional.of(agencia));
        Agencia resultado = agenciaService.obtenerAgenciaPorId(1);
        assertEquals("Agencia Elite", resultado.getNombreAgencia());
    }

    @Test
    void actualizarAgencia_Existe_DeberiaGuardar() {
        when(agenciaRepository.existsById(1)).thenReturn(true);
        agenciaService.actualizarAgencia(1, agencia);
        verify(agenciaRepository, times(1)).save(agencia);
    }

    @Test
    void eliminarAgencia_Existe_DeberiaEliminar() {
        when(agenciaRepository.existsById(1)).thenReturn(true);
        agenciaService.eliminarAgencia(1);
        verify(agenciaRepository, times(1)).deleteById(1);
    }
}
