package com.rnfc.monolito.partido.service;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.rnfc.monolito.jugador.service.JugadorService;
import com.rnfc.monolito.partido.model.IncidenciaPartido;
import com.rnfc.monolito.partido.repository.IncidenciaRepository;

@Service
public class IncidenciaService {
    @Autowired
    private IncidenciaRepository incidenciaRepository;

    @Autowired
    private JugadorService jugadorService;

    public void guardarIncidencia(IncidenciaPartido i) {
        if (this.incidenciaRepository.existsByPartido_IdPartidoAndIdJugadorAndMinutoAndTipoIncidencia_IdTipoIncidencia(
                i.getPartido().getIdPartido(),
                i.getIdJugador(),
                i.getMinuto(),
                i.getTipoIncidencia().getIdTipoIncidencia())) {
            throw new IllegalArgumentException("Error: Esta incidencia ya fue registrada para este jugador en este minuto.");
        }

        validarJugador(i.getIdJugador());
        this.incidenciaRepository.save(i);
    }

    public List<IncidenciaPartido> listarTodos() {
        return this.incidenciaRepository.findAll();
    }

    public IncidenciaPartido buscarPorId(Integer id) {
        return this.incidenciaRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("La incidencia con ID " + id + " no existe"));
    }

    public List<IncidenciaPartido> listarPorPartido(Integer idPartido) {
        return this.incidenciaRepository.findByPartido_IdPartido(idPartido);
    }

    public List<IncidenciaPartido> listarPorJugador(Integer idJugador) {
        return this.incidenciaRepository.findByIdJugador(idJugador);
    }

    public void modificarIncidencia(Integer id, IncidenciaPartido incidenciaActualizada) {
        if (!this.incidenciaRepository.existsById(id)) {
            throw new IllegalArgumentException("Error: La incidencia con ID " + id + " no existe.");
        }

        validarJugador(incidenciaActualizada.getIdJugador());
        incidenciaActualizada.setIdIncidencia(id);
        this.incidenciaRepository.save(incidenciaActualizada);
    }

    public void eliminarIncidencia(Integer id) {
        if (!this.incidenciaRepository.existsById(id)) {
            throw new IllegalArgumentException("Error: La incidencia con el ID " + id + " no existe.");
        }
        this.incidenciaRepository.deleteById(id);
    }

    private void validarJugador(Integer idJugador) {
        if (!this.jugadorService.jugadorExiste(idJugador)) {
            throw new IllegalArgumentException("Error: El jugador con ID " + idJugador + " no existe en el registro nacional.");
        }
    }
}
