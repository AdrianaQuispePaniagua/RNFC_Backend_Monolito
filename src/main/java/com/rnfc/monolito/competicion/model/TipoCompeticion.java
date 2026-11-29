package com.rnfc.monolito.competicion.model;

import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.validation.constraints.NotBlank;

@Entity
public class TipoCompeticion {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private int idTipoCompeticion;
    @NotBlank(message = "El nombre del tipo de competicion no puede estar vacio")
    private String nombreTipoCompeticion;

    

    public TipoCompeticion() {
        this.nombreTipoCompeticion="";
    }

    public int getIdTipoCompeticion() {
        return idTipoCompeticion;
    }

    public void setIdTipoCompeticion(int idTipoCompeticion) {
        this.idTipoCompeticion = idTipoCompeticion;
    }

    public String getNombreTipoCompeticion() {
        return nombreTipoCompeticion;
    }

    public void setNombreTipoCompeticion(String nombreTipoCompeticion) {
        this.nombreTipoCompeticion = nombreTipoCompeticion;
    }

    
    

}
