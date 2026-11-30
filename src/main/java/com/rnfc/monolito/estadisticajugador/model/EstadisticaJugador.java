package com.rnfc.monolito.estadisticajugador.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;

@Entity
@Table(name = "estadistica_jugador")
public class EstadisticaJugador {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_estadistica")
    private Integer idEstadistica;

    @NotNull(message = "El id del jugador es obligatorio")
    @Column(name = "id_jugador", nullable = false)
    private Integer idJugador;

    @Min(value = 0, message = "Los partidos jugados no pueden ser negativos")
    @Column(name = "partidos_jugados")
    private Integer partidosJugados;

    @Min(value = 0, message = "Los goles no pueden ser negativos")
    @Column(name = "goles")
    private Integer goles;

    @Min(value = 0, message = "Las asistencias no pueden ser negativas")
    @Column(name = "asistencias")
    private Integer asistencias;

    @Min(value = 0, message = "Las tarjetas amarillas no pueden ser negativas")
    @Column(name = "tarjetas_amarillas")
    private Integer tarjetasAmarillas;

    @Min(value = 0, message = "Las tarjetas rojas no pueden ser negativas")
    @Column(name = "tarjetas_rojas")
    private Integer tarjetasRojas;

    @Min(value = 0, message = "Los minutos jugados no pueden ser negativos")
    @Column(name = "minutos_jugados")
    private Integer minutosJugados;

    // Competición y temporada a las que corresponden los números (null = totales sin desglose)
    @Column(name = "id_competicion")
    private Integer idCompeticion;

    @Column(name = "temporada")
    private Integer temporada;

    public EstadisticaJugador() {
        this.partidosJugados = 0;
        this.goles = 0;
        this.asistencias = 0;
        this.tarjetasAmarillas = 0;
        this.tarjetasRojas = 0;
        this.minutosJugados = 0;
    }

    public Integer getIdEstadistica() {
        return idEstadistica;
    }

    public void setIdEstadistica(Integer idEstadistica) {
        this.idEstadistica = idEstadistica;
    }

    public Integer getIdJugador() {
        return idJugador;
    }

    public void setIdJugador(Integer idJugador) {
        this.idJugador = idJugador;
    }

    public Integer getPartidosJugados() {
        return partidosJugados;
    }

    public void setPartidosJugados(Integer partidosJugados) {
        this.partidosJugados = partidosJugados;
    }

    public Integer getGoles() {
        return goles;
    }

    public void setGoles(Integer goles) {
        this.goles = goles;
    }

    public Integer getAsistencias() {
        return asistencias;
    }

    public void setAsistencias(Integer asistencias) {
        this.asistencias = asistencias;
    }

    public Integer getTarjetasAmarillas() {
        return tarjetasAmarillas;
    }

    public void setTarjetasAmarillas(Integer tarjetasAmarillas) {
        this.tarjetasAmarillas = tarjetasAmarillas;
    }

    public Integer getTarjetasRojas() {
        return tarjetasRojas;
    }

    public void setTarjetasRojas(Integer tarjetasRojas) {
        this.tarjetasRojas = tarjetasRojas;
    }

    public Integer getMinutosJugados() {
        return minutosJugados;
    }

    public void setMinutosJugados(Integer minutosJugados) {
        this.minutosJugados = minutosJugados;
    }

    public Integer getIdCompeticion() {
        return idCompeticion;
    }

    public void setIdCompeticion(Integer idCompeticion) {
        this.idCompeticion = idCompeticion;
    }

    public Integer getTemporada() {
        return temporada;
    }

    public void setTemporada(Integer temporada) {
        this.temporada = temporada;
    }
}
