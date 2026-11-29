package com.rnfc.monolito.jugador.model;


import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;

@Entity
public class PieDominante {
    @Id
    @GeneratedValue(strategy=GenerationType.IDENTITY)
    private Integer idPieDominante;
    private String descripcion;
    public PieDominante() {
        this.descripcion="";
    }
    public Integer getIdPieDominante() {
        return idPieDominante;
    }
    public void setIdPieDominante(Integer idPieDominante) {
        this.idPieDominante = idPieDominante;
    }
    public String getDescripcion() {
        return descripcion;
    }
    public void setDescripcion(String descripcion) {
        this.descripcion = descripcion;
    }

    

    
}
