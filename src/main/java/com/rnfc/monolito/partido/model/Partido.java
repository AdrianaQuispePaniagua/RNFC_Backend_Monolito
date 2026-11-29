package com.rnfc.monolito.partido.model;

import java.time.LocalDate;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.fasterxml.jackson.annotation.JsonPropertyOrder;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.validation.constraints.NotNull;

@Entity
@JsonPropertyOrder({
    "idPartido",
    "idCompeticion",
    "fase",
    "jornada",
    "idClubLocal",
    "idClubVisitante",
    "golesLocal",
    "golesVisitante",
    "penalesLocal",
    "penalesVisitante",
    "fechaPartido",
    "estadio"
})
public class Partido {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer idPartido;

    @NotNull(message = "La competición no puede ser nula")
    private Integer idCompeticion;

    @NotNull(message = "El club local no puede ser nulo")
    private Integer idClubLocal;

    @NotNull(message = "El club visitante no puede ser nulo")
    private Integer idClubVisitante;

    @NotNull(message = "La fecha del partido no puede ser nula")
    @JsonFormat(pattern = "dd-MM-yyyy")
    private LocalDate fechaPartido;

    @NotNull(message = "Los goles locales no pueden ser nulos")
    private Integer golesLocal;

    @NotNull(message = "Los goles visitantes no pueden ser nulos")
    private Integer golesVisitante;

    // Opcional: los partidos de fase final (cuartos, semifinal, final) no tienen jornada
    private Integer jornada;

    // Etapa del torneo: "Primera rueda", "Grupo A", "Final"...
    @Column(length = 100)
    private String fase;

    @Column(length = 200)
    private String estadio;

    // Solo si se definió por penales
    private Integer penalesLocal;
    private Integer penalesVisitante;

    public Partido() {
        this.idCompeticion = null;
        this.idClubLocal = null;
        this.idClubVisitante = null;
        this.fechaPartido = null;
        this.golesLocal = null;
        this.golesVisitante = null;
        this.jornada = null;
    }

    public Integer getIdPartido() {
        return idPartido;
    }

    public void setIdPartido(Integer idPartido) {
        this.idPartido = idPartido;
    }

    public Integer getIdCompeticion() {
        return idCompeticion;
    }

    public void setIdCompeticion(Integer idCompeticion) {
        this.idCompeticion = idCompeticion;
    }

    public Integer getIdClubLocal() {
        return idClubLocal;
    }

    public void setIdClubLocal(Integer idClubLocal) {
        this.idClubLocal = idClubLocal;
    }

    public Integer getIdClubVisitante() {
        return idClubVisitante;
    }

    public void setIdClubVisitante(Integer idClubVisitante) {
        this.idClubVisitante = idClubVisitante;
    }

    public LocalDate getFechaPartido() {
        return fechaPartido;
    }

    public void setFechaPartido(LocalDate fechaPartido) {
        this.fechaPartido = fechaPartido;
    }

    public Integer getGolesLocal() {
        return golesLocal;
    }

    public void setGolesLocal(Integer golesLocal) {
        this.golesLocal = golesLocal;
    }

    public Integer getGolesVisitante() {
        return golesVisitante;
    }

    public void setGolesVisitante(Integer golesVisitante) {
        this.golesVisitante = golesVisitante;
    }

    public Integer getJornada() {
        return jornada;
    }

    public void setJornada(Integer jornada) {
        this.jornada = jornada;
    }

    public String getFase() {
        return fase;
    }

    public void setFase(String fase) {
        this.fase = fase;
    }

    public String getEstadio() {
        return estadio;
    }

    public void setEstadio(String estadio) {
        this.estadio = estadio;
    }

    public Integer getPenalesLocal() {
        return penalesLocal;
    }

    public void setPenalesLocal(Integer penalesLocal) {
        this.penalesLocal = penalesLocal;
    }

    public Integer getPenalesVisitante() {
        return penalesVisitante;
    }

    public void setPenalesVisitante(Integer penalesVisitante) {
        this.penalesVisitante = penalesVisitante;
    }

}
