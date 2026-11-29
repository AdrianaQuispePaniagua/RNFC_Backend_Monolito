package com.rnfc.monolito.jugador.service;

import java.util.List;

import org.springframework.stereotype.Service;

import com.rnfc.monolito.jugador.model.PerfilJugador;
import com.rnfc.monolito.jugador.model.TrayectoriaJugador;
import com.rnfc.monolito.jugador.repository.PerfilJugadorRepository;
import com.rnfc.monolito.jugador.repository.TrayectoriaJugadorRepository;

@Service
public class PerfilJugadorService {

    // Perfil (foto, resumen, fuente) y trayectoria del jugador, en una sola respuesta
    public record PerfilConTrayectoria(PerfilJugador perfil, List<TrayectoriaJugador> trayectoria) {
    }

    private final PerfilJugadorRepository perfilJugadorRepository;
    private final TrayectoriaJugadorRepository trayectoriaJugadorRepository;

    public PerfilJugadorService(
            PerfilJugadorRepository perfilJugadorRepository,
            TrayectoriaJugadorRepository trayectoriaJugadorRepository) {
        this.perfilJugadorRepository = perfilJugadorRepository;
        this.trayectoriaJugadorRepository = trayectoriaJugadorRepository;
    }

    public PerfilConTrayectoria obtenerPerfil(Integer idJugador) {
        PerfilJugador perfil = perfilJugadorRepository.findByJugador_IdJugador(idJugador)
                .orElseThrow(() -> new IllegalArgumentException(
                        "Error: El jugador con ID " + idJugador + " no tiene perfil registrado."));
        return new PerfilConTrayectoria(perfil,
                trayectoriaJugadorRepository.findByJugador_IdJugadorOrderByOrdenAsc(idJugador));
    }
}
