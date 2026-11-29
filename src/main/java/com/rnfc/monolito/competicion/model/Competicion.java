package com.rnfc.monolito.competicion.model;

import java.time.LocalDate;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.fasterxml.jackson.annotation.JsonPropertyOrder;

import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

@Entity
@JsonPropertyOrder({
    "idCompeticion",
    "nombreCompeticion",
    "tipoCompetencia",
    "annoTemporada",
    "fechaInicio",
    "fechaTermino"
})
public class Competicion {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer idCompeticion;

    @NotBlank(message = "El nombre de la competición no puede estar vacío")
    private String nombreCompeticion;

    @NotNull(message = "El año de la temporada es obligatorio")
    private Integer annoTemporada;

    @NotNull(message = "La fecha de inicio no puede ser nula")
    @JsonFormat(pattern = "dd-MM-yyyy")
    private LocalDate fechaInicio;

    @NotNull(message = "La fecha de término no puede ser nula")
    @JsonFormat(pattern = "dd-MM-yyyy")
    private LocalDate fechaTermino;

    @ManyToOne
    @JoinColumn(name = "id_tipo_competencia")
    @NotNull(message = "Debe asignar un tipo de competición") 
    private TipoCompeticion tipoCompeticion;

    public Competicion() {
        this.nombreCompeticion = "";
        this.annoTemporada = null;
        this.fechaInicio = null;
        this.fechaTermino = null;
    }

    public Integer getIdCompeticion() {
        return idCompeticion;
    }

    public void setIdCompeticion(Integer idCompeticion) {
        this.idCompeticion = idCompeticion;
    }

    public String getNombreCompeticion() {
        return nombreCompeticion;
    }

    public void setNombreCompeticion(String nombreCompeticion) {
        this.nombreCompeticion = nombreCompeticion;
    }

    public Integer getAnnoTemporada() {
        return annoTemporada;
    }

    public void setAnnoTemporada(Integer annoTemporada) {
        this.annoTemporada = annoTemporada;
    }

    public LocalDate getFechaInicio() {
        return fechaInicio;
    }

    public void setFechaInicio(LocalDate fechaInicio) {
        this.fechaInicio = fechaInicio;
    }

    public LocalDate getFechaTermino() {
        return fechaTermino;
    }

    public void setFechaTermino(LocalDate fechaTermino) {
        this.fechaTermino = fechaTermino;
    }

    public TipoCompeticion getTipoCompeticion() {
        return tipoCompeticion;
    }

    public void setTipoCompeticion(TipoCompeticion tipoCompeticion) {
        this.tipoCompeticion = tipoCompeticion;
    }

}
