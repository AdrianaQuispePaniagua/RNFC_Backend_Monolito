package com.rnfc.monolito.common.seed;

import java.util.List;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

/**
 * Forma de los JSON que genera el scraping de Wikipedia del frontend
 * (npm run scraping:ligas y npm run scraping:perfiles en RNFC_react).
 * Solo se declaran los campos que usa el seed; el resto se ignora.
 */
public final class DatosSeedWikipedia {

    private DatosSeedWikipedia() {
    }

    // ---------- ligas.json ----------

    @JsonIgnoreProperties(ignoreUnknown = true)
    public record ArchivoLigas(Integer temporada, List<Liga> ligas) {
    }

    @JsonIgnoreProperties(ignoreUnknown = true)
    public record Liga(
            Integer id,
            String nombre,
            String tipo,
            String genero,
            Integer temporada,
            Fuente fuente,
            Campeon campeon,
            List<ClubLiga> clubes,
            List<PosicionLiga> posiciones,
            List<PartidoLiga> partidos,
            List<GoleadorLiga> goleadores,
            String error) {
    }

    @JsonIgnoreProperties(ignoreUnknown = true)
    public record Fuente(String titulo, String url, String licencia) {
    }

    @JsonIgnoreProperties(ignoreUnknown = true)
    public record Campeon(String club, String clubId) {
    }

    // id: clave del club dentro de la liga; codigo: clave estable entre ligas y temporadas
    @JsonIgnoreProperties(ignoreUnknown = true)
    public record ClubLiga(
            String id,
            String codigo,
            String nombre,
            String entrenador,
            String estadio,
            boolean participante) {
    }

    @JsonIgnoreProperties(ignoreUnknown = true)
    public record PosicionLiga(
            String grupo,
            Integer posicion,
            String clubId,
            Integer pj,
            Integer pg,
            Integer pe,
            Integer pp,
            Integer gf,
            Integer gc,
            Integer puntos) {
    }

    @JsonIgnoreProperties(ignoreUnknown = true)
    public record PartidoLiga(
            String fase,
            Integer jornada,
            String fecha,
            String localId,
            String visitaId,
            Integer golesLocal,
            Integer golesVisita,
            Penales penales,
            String estadio) {
    }

    @JsonIgnoreProperties(ignoreUnknown = true)
    public record Penales(Integer local, Integer visita) {
    }

    @JsonIgnoreProperties(ignoreUnknown = true)
    public record GoleadorLiga(String jugador, String jugadorId, Integer goles, Integer partidos) {
    }

    // ---------- perfiles-jugadores.json ----------

    @JsonIgnoreProperties(ignoreUnknown = true)
    public record ArchivoPerfiles(Integer temporada, List<Perfil> perfiles) {
    }

    // id: clave estable del jugador (se guarda en jugador.codigo)
    @JsonIgnoreProperties(ignoreUnknown = true)
    public record Perfil(
            String id,
            String nombre,
            String nombreCompleto,
            String apodo,
            String fechaNacimiento,
            String lugarNacimiento,
            List<String> nacionalidades,
            Double altura,
            Integer peso,
            String pieHabil,
            String posicion,
            String posicionDetalle,
            Integer dorsal,
            String clubCodigo,
            String debut,
            Integer golesEnClubes,
            List<PasoTrayectoria> trayectoria,
            String resumen,
            Foto foto,
            String wikipedia,
            FuentePerfil fuente) {
    }

    @JsonIgnoreProperties(ignoreUnknown = true)
    public record PasoTrayectoria(String club, Integer desde, Integer hasta, boolean actual, boolean prestamo) {
    }

    @JsonIgnoreProperties(ignoreUnknown = true)
    public record Foto(String url, String miniatura, String autor, String licencia, String urlLicencia, String pagina) {
    }

    @JsonIgnoreProperties(ignoreUnknown = true)
    public record FuentePerfil(String nombre, String licencia) {
    }
}
