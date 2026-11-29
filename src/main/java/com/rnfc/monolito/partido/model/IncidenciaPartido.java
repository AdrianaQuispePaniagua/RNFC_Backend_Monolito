package com.rnfc.monolito.partido.model;

import com.fasterxml.jackson.annotation.JsonIncludeProperties;

import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.validation.constraints.NotNull;

@Entity
public class IncidenciaPartido {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer idIncidencia;

    @ManyToOne
    @JoinColumn(name = "id_partido") 
    @JsonIncludeProperties("idPartido")
    @NotNull(message = "El partido no puede ser nulo")
    private Partido partido;

    @NotNull(message = "El ID del jugador no puede ser nulo")
    private Integer idJugador;

    @NotNull(message = "El minuto de la incidencia no puede ser nulo")
    private Integer minuto;

    @NotNull(message = "El minuto agregado no puede ser nulo")
    private Integer minutoAgregado;

    @ManyToOne
    @JoinColumn(name = "id_tipo_incidencia") 
    @NotNull(message = "El tipo de incidencia no puede ser nulo")
    private TipoIncidencia tipoIncidencia;

    public IncidenciaPartido() {
        this.idJugador = null;
        this.minuto = null;
        this.minutoAgregado = null;
    }

    public Integer getIdIncidencia() {
        return idIncidencia;
    }

    public void setIdIncidencia(Integer idIncidencia) {
        this.idIncidencia = idIncidencia;
    }

    public Partido getPartido() {
        return partido;
    }

    public void setPartido(Partido partido) {
        this.partido = partido;
    }

    public Integer getIdJugador() {
        return idJugador;
    }

    public void setIdJugador(Integer idJugador) {
        this.idJugador = idJugador;
    }

    public Integer getMinuto() {
        return minuto;
    }

    public void setMinuto(Integer minuto) {
        this.minuto = minuto;
    }

    public TipoIncidencia getTipoIncidencia() {
        return tipoIncidencia;
    }

    public void setTipoIncidencia(TipoIncidencia tipoIncidencia) {
        this.tipoIncidencia = tipoIncidencia;
    }

    public Integer getMinutoAgregado() {
        return minutoAgregado;
    }

    public void setMinutoAgregado(Integer minutoAgregado) {
        this.minutoAgregado = minutoAgregado;
    }
    

}
