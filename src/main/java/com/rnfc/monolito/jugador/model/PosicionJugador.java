package com.rnfc.monolito.jugador.model;

import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;

@Entity
public class PosicionJugador {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer idPosicionJugador;
    private String descripcion;
    public PosicionJugador() {
        this.descripcion="";
    }
    public Integer getIdPosicionJugador() {
        return idPosicionJugador;
    }
    public void setIdPosicionJugador(Integer idPosicionJugador) {
        this.idPosicionJugador = idPosicionJugador;
    }
    public String getDescripcion() {
        return descripcion;
    }
    public void setDescripcion(String descripcion) {
        this.descripcion = descripcion;
    }

    

    
}
