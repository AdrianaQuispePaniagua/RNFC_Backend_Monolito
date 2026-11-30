package com.rnfc.monolito.jugador.service;

import java.util.List;
import java.util.Objects;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import com.rnfc.monolito.club.service.ClubService;
import com.rnfc.monolito.geo.service.NacionalidadService;
import com.rnfc.monolito.jugador.model.Jugador;
import com.rnfc.monolito.jugador.repository.JugadorRepository;
import com.rnfc.monolito.jugador.repository.PerfilJugadorRepository;
import com.rnfc.monolito.jugador.repository.TrayectoriaJugadorRepository;

@Service
public class JugadorService {
    public static final int DORSAL_MINIMO = 1;
    public static final int DORSAL_MAXIMO = 99;

    @Autowired
    private JugadorRepository jugadorRepository;

    @Autowired
    private NacionalidadService nacionalidadService;

    @Autowired
    private ClubService clubService;

    @Autowired
    private PerfilJugadorRepository perfilJugadorRepository;

    @Autowired
    private TrayectoriaJugadorRepository trayectoriaJugadorRepository;

    @Transactional
    public void guardarJugador(Jugador jugador) {
        if (this.jugadorRepository.existsByPNombreAndPApellido(jugador.getpNombre(), jugador.getpApellido())) {
            throw new IllegalArgumentException("Error: Ya existe un jugador registrado con ese nombre y apellido.");
        }

        validarNacionalidadYClub(jugador);
        validarDorsal(jugador.getDorsal());
        liberarDorsal(jugador);
        this.jugadorRepository.save(jugador);
    }

    public List<Jugador> listarTodos() {
        return this.jugadorRepository.findAll();
    }

    public List<Jugador> listarPorGestor(String emailGestor) {
        return this.jugadorRepository.findByEmailCreador(emailGestor);
    }

    public Jugador buscarPorId(Integer id) {
        return this.jugadorRepository.findById(id).orElseThrow(() ->
            new IllegalArgumentException("Error: El Jugador con ID " + id + " no existe en los registros."));
    }

    // El perfil y la trayectoria dependen del jugador (clave foránea): se borran con él
    @Transactional
    public void eliminarJugador(Integer id) {
        if (!this.jugadorRepository.existsById(id)) {
            throw new IllegalArgumentException("Error: El jugador con el ID " + id + " no existe.");
        }
        this.trayectoriaJugadorRepository.deleteAll(
                this.trayectoriaJugadorRepository.findByJugador_IdJugadorOrderByOrdenAsc(id));
        this.perfilJugadorRepository.findByJugador_IdJugador(id).ifPresent(this.perfilJugadorRepository::delete);
        this.jugadorRepository.deleteById(id);
    }

    @Transactional
    public void modificarJugador(Integer id, Jugador jugadorActualizado) {
        Jugador actual = this.jugadorRepository.findById(id).orElseThrow(() ->
            new IllegalArgumentException("Error: El jugador con el ID " + id + " no existe."));

        validarNacionalidadYClub(jugadorActualizado);
        jugadorActualizado.setIdJugador(id);
        // No se editan: quién lo creó (de eso depende quién puede editarlo), cuándo y su código del seed
        jugadorActualizado.setEmailCreador(actual.getEmailCreador());
        jugadorActualizado.setFechaRegistro(actual.getFechaRegistro());
        jugadorActualizado.setCodigo(actual.getCodigo());
        validarDorsal(jugadorActualizado.getDorsal());
        liberarDorsal(jugadorActualizado);
        this.jugadorRepository.save(jugadorActualizado);
    }

    /**
     * Un gestor solo puede cambiar los jugadores que creó; el administrador, cualquiera.
     * Si no puede, lanza AccessDeniedException (403).
     */
    public void verificarQuePuedeEditar(Integer idJugador, Authentication authentication) {
        Jugador jugador = buscarPorId(idJugador);
        boolean esAdmin = authentication.getAuthorities().stream()
                .anyMatch(rol -> "ROL_ADM".equals(rol.getAuthority()));
        if (!esAdmin && !authentication.getName().equals(jugador.getEmailCreador())) {
            throw new AccessDeniedException("El jugador " + idJugador + " no fue creado por " + authentication.getName());
        }
    }

    public boolean jugadorExiste(Integer id) {
        return this.jugadorRepository.existsById(id);
    }

    private static void validarDorsal(Integer dorsal) {
        if (dorsal != null && (dorsal < DORSAL_MINIMO || dorsal > DORSAL_MAXIMO)) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST,
                    "El dorsal debe estar entre " + DORSAL_MINIMO + " y " + DORSAL_MAXIMO + ".");
        }
    }

    /**
     * El dorsal es único dentro del club: si otro jugador del mismo club ya lo usa, se le quita
     * (queda sin dorsal) y el número pasa al jugador que se está guardando.
     */
    private void liberarDorsal(Jugador jugador) {
        if (jugador.getDorsal() == null || jugador.getIdClubActual() == null) {
            return;
        }
        List<Jugador> anteriores = this.jugadorRepository
                .findByIdClubActualAndDorsal(jugador.getIdClubActual(), jugador.getDorsal()).stream()
                .filter(otro -> !Objects.equals(otro.getIdJugador(), jugador.getIdJugador()))
                .toList();
        if (!anteriores.isEmpty()) {
            anteriores.forEach(otro -> otro.setDorsal(null));
            this.jugadorRepository.saveAll(anteriores);
        }
    }

    private void validarNacionalidadYClub(Jugador jugador) {
        if (!this.nacionalidadService.nacionalidadExiste(jugador.getIdNacionalidad())) {
            throw new IllegalArgumentException("Error: La nacionalidad con ID " + jugador.getIdNacionalidad() + " no existe en el sistema geográfico.");
        }

        if (!this.clubService.clubExiste(jugador.getIdClubActual())) {
            throw new IllegalArgumentException("Error: El club con ID " + jugador.getIdClubActual() + " no está registrado en la asociación de clubes.");
        }
    }
}
