package com.rnfc.monolito.geo.model;


import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;

@Entity
public class Region {
    @Id
    @GeneratedValue(strategy =  GenerationType.IDENTITY)
    private int id_region;

    @ManyToOne
    @JoinColumn(name = "id_pais")
    private Pais pais;

    private String nombre;

    public Region() {
        this.id_region = 0;
        this.nombre = "";
        this.pais = new Pais();
    }

    public int getId_region() {
        return id_region;
    }

    public void setId_region(int id_region) {
        this.id_region = id_region;
    }

    public Pais getPais() {
        return pais;
    }

    public void setPais(Pais pais) {
        this.pais = pais;
    }

    public String getNombre() {
        return nombre;
    }

    public void setNombre(String nombre) {
        this.nombre = nombre;
    }
}
