package com.rnfc.monolito.jugador.service;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.rnfc.monolito.jugador.model.Jugador;
import com.rnfc.monolito.jugador.model.PerfilJugador;
import com.rnfc.monolito.jugador.model.TrayectoriaJugador;
import com.rnfc.monolito.jugador.repository.JugadorRepository;
import com.rnfc.monolito.jugador.repository.PerfilJugadorRepository;
import com.rnfc.monolito.jugador.repository.TrayectoriaJugadorRepository;

import jakarta.validation.Valid;
import jakarta.validation.constraints.AssertTrue;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

@Service
public class PerfilJugadorService {

    // Fuente de los perfiles creados desde la app (los del seed dicen "Wikipedia")
    public static final String FUENTE_GESTOR = "Gestor deportivo";

    // Vacío o una URL http(s): evita enlaces javascript: en la ficha
    private static final String URL = "^(https?://\\S+)?$";

    // Perfil (foto, resumen, fuente) y trayectoria del jugador, en una sola respuesta
    public record PerfilConTrayectoria(PerfilJugador perfil, List<TrayectoriaJugador> trayectoria) {
    }

    /** Lo que se puede editar del perfil. Los textos vacíos se guardan como null. */
    public record DatosPerfil(
            @Size(max = 200, message = "El nombre completo admite hasta 200 caracteres") String nombreCompleto,
            @Size(max = 100, message = "El apodo admite hasta 100 caracteres") String apodo,
            @Size(max = 200, message = "El lugar de nacimiento admite hasta 200 caracteres") String lugarNacimiento,
            @Min(value = 30, message = "El peso debe estar entre 30 y 150 kg")
            @Max(value = 150, message = "El peso debe estar entre 30 y 150 kg") Integer pesoKg,
            @Size(max = 100, message = "La posición detallada admite hasta 100 caracteres") String posicionDetalle,
            @Size(max = 200, message = "El debut admite hasta 200 caracteres") String debut,
            @Min(value = 0, message = "Los goles en clubes no pueden ser negativos")
            @Max(value = 2000, message = "Los goles en clubes no pueden superar 2000") Integer golesEnClubes,
            @Size(max = 2000, message = "El resumen admite hasta 2000 caracteres") String resumen,
            @Size(max = 1000, message = "La URL de la foto admite hasta 1000 caracteres")
            @Pattern(regexp = URL, message = "La foto debe ser una URL http o https") String fotoUrl,
            @Size(max = 300, message = "El autor de la foto admite hasta 300 caracteres") String fotoAutor,
            @Size(max = 100, message = "La licencia de la foto admite hasta 100 caracteres") String fotoLicencia,
            @Size(max = 300, message = "La URL de la licencia admite hasta 300 caracteres")
            @Pattern(regexp = URL, message = "La licencia debe ser una URL http o https") String fotoUrlLicencia,
            @Size(max = 40, message = "La trayectoria admite hasta 40 clubes") List<@Valid DatosPaso> trayectoria) {
    }

    /** Un club de la trayectoria. Si es el actual, no lleva año de término. */
    public record DatosPaso(
            @NotBlank(message = "Cada club de la trayectoria necesita nombre")
            @Size(max = 150, message = "El nombre del club admite hasta 150 caracteres") String club,
            @Min(value = 1900, message = "El año debe estar entre 1900 y 2100")
            @Max(value = 2100, message = "El año debe estar entre 1900 y 2100") Integer anioDesde,
            @Min(value = 1900, message = "El año debe estar entre 1900 y 2100")
            @Max(value = 2100, message = "El año debe estar entre 1900 y 2100") Integer anioHasta,
            Boolean actual,
            Boolean prestamo) {

        @AssertTrue(message = "El año de término no puede ser anterior al de inicio")
        public boolean isRangoValido() {
            return anioDesde == null || anioHasta == null || anioHasta >= anioDesde;
        }
    }

    private final PerfilJugadorRepository perfilJugadorRepository;
    private final TrayectoriaJugadorRepository trayectoriaJugadorRepository;
    private final JugadorRepository jugadorRepository;

    public PerfilJugadorService(
            PerfilJugadorRepository perfilJugadorRepository,
            TrayectoriaJugadorRepository trayectoriaJugadorRepository,
            JugadorRepository jugadorRepository) {
        this.perfilJugadorRepository = perfilJugadorRepository;
        this.trayectoriaJugadorRepository = trayectoriaJugadorRepository;
        this.jugadorRepository = jugadorRepository;
    }

    public PerfilConTrayectoria obtenerPerfil(Integer idJugador) {
        PerfilJugador perfil = perfilJugadorRepository.findByJugador_IdJugador(idJugador)
                .orElseThrow(() -> new IllegalArgumentException(
                        "Error: El jugador con ID " + idJugador + " no tiene perfil registrado."));
        return new PerfilConTrayectoria(perfil,
                trayectoriaJugadorRepository.findByJugador_IdJugadorOrderByOrdenAsc(idJugador));
    }

    /**
     * Crea o reemplaza el perfil y la trayectoria del jugador. Los datos que no vienen del
     * formulario (fuente, licencia, artículo de Wikipedia) se conservan; la miniatura y la página
     * de Commons se borran si cambia la foto, porque eran de la anterior.
     */
    @Transactional
    public PerfilConTrayectoria guardarPerfil(Integer idJugador, DatosPerfil datos) {
        Jugador jugador = jugadorRepository.findById(idJugador)
                .orElseThrow(() -> new IllegalArgumentException(
                        "Error: El Jugador con ID " + idJugador + " no existe en los registros."));

        PerfilJugador perfil = perfilJugadorRepository.findByJugador_IdJugador(idJugador).orElseGet(() -> {
            PerfilJugador nuevo = new PerfilJugador();
            nuevo.setJugador(jugador);
            nuevo.setFuente(FUENTE_GESTOR);
            return nuevo;
        });

        String fotoUrl = texto(datos.fotoUrl());
        if (!Objects.equals(fotoUrl, perfil.getFotoUrl())) {
            perfil.setFotoMiniaturaUrl(null);
            perfil.setFotoPagina(null);
        }
        perfil.setFotoUrl(fotoUrl);
        perfil.setFotoAutor(texto(datos.fotoAutor()));
        perfil.setFotoLicencia(texto(datos.fotoLicencia()));
        perfil.setFotoUrlLicencia(texto(datos.fotoUrlLicencia()));
        perfil.setNombreCompleto(texto(datos.nombreCompleto()));
        perfil.setApodo(texto(datos.apodo()));
        perfil.setLugarNacimiento(texto(datos.lugarNacimiento()));
        perfil.setPesoKg(datos.pesoKg());
        perfil.setPosicionDetalle(texto(datos.posicionDetalle()));
        perfil.setDebut(texto(datos.debut()));
        perfil.setGolesEnClubes(datos.golesEnClubes());
        perfil.setResumen(texto(datos.resumen()));
        perfil = perfilJugadorRepository.save(perfil);

        trayectoriaJugadorRepository.deleteAll(
                trayectoriaJugadorRepository.findByJugador_IdJugadorOrderByOrdenAsc(idJugador));
        List<DatosPaso> recibidos = datos.trayectoria() == null ? List.of() : datos.trayectoria();
        List<TrayectoriaJugador> pasos = new ArrayList<>();
        for (int orden = 0; orden < recibidos.size(); orden++) {
            DatosPaso recibido = recibidos.get(orden);
            boolean actual = Boolean.TRUE.equals(recibido.actual());
            TrayectoriaJugador paso = new TrayectoriaJugador();
            paso.setJugador(jugador);
            paso.setOrden(orden);
            paso.setClub(recibido.club().trim());
            paso.setAnioDesde(recibido.anioDesde());
            paso.setAnioHasta(actual ? null : recibido.anioHasta());
            paso.setActual(actual);
            paso.setPrestamo(Boolean.TRUE.equals(recibido.prestamo()));
            pasos.add(paso);
        }
        return new PerfilConTrayectoria(perfil, trayectoriaJugadorRepository.saveAll(pasos));
    }

    private static String texto(String valor) {
        return valor == null || valor.isBlank() ? null : valor.trim();
    }
}
