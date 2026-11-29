package com.rnfc.monolito.agencia.model;

import java.util.Date;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.fasterxml.jackson.annotation.JsonPropertyOrder;

import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.validation.constraints.NotNull;

@Entity
@JsonPropertyOrder({
    "idContrato",
    "idJugador",
    "idClub",
    "fechaInic",
    "fechaFin",
    "idAgencia",
    "activo"
})
public class Contrato {

    @Id
    @GeneratedValue(strategy=GenerationType.IDENTITY)
    private Integer idContrato;

    @NotNull(message = "El ID del jugador no puede estar vacío")
    private Integer idJugador;

    @NotNull(message = "El ID del club no puede estar vacío")
    private Integer idClub;

    @NotNull(message = "La fecha de inicio no puede estar vacía")
    @JsonFormat(pattern = "dd-MM-yyyy")
    private Date    fechaInic;

    @NotNull(message = "La fecha de fin no puede estar vacía")
    @JsonFormat(pattern = "dd-MM-yyyy")
    private Date    fechaFin;

    @ManyToOne
    @JoinColumn(name="idAgencia")
    private Agencia idAgencia;

    @NotNull(message = "El estado del contrato no puede estar vacío")
    private Boolean activo;

    public Contrato() {
        this.idJugador = 0;
        this.idClub = 0;
        this.fechaInic = null;
        this.fechaFin = null;
        this.activo = false;
    }

    public Integer getIdContrato() {
        return idContrato;
    }

    public void setIdContrato(Integer idContrato) {
        this.idContrato = idContrato;
    }

    public Integer getIdJugador() {
        return idJugador;
    }

    public void setIdJugador(Integer idJugador) {
        this.idJugador = idJugador;
    }

    public Integer getIdClub() {
        return idClub;
    }

    public void setIdClub(Integer idClub) {
        this.idClub = idClub;
    }

    public Date getFechaInic() {
        return fechaInic;
    }

    public void setFechaInic(Date fechaInic) {
        this.fechaInic = fechaInic;
    }

    public Date getFechaFin() {
        return fechaFin;
    }

    public void setFechaFin(Date fechaFin) {
        this.fechaFin = fechaFin;
    }

    public Agencia getIdAgencia() {
        return idAgencia;
    }

    public void setIdAgencia(Agencia idAgencia) {
        this.idAgencia = idAgencia;
    }

    public Boolean getActivo() {
        return activo;
    }

    public void setActivo(Boolean activo) {
        this.activo = activo;
    }

    
    

}

