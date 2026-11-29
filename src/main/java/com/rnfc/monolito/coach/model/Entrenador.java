package com.rnfc.monolito.coach.model;

import java.sql.Date;
import java.time.LocalDate;

import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import org.springframework.cglib.core.Local;

@Entity
public class Entrenador {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private int idEntrenador;
    
    private String pnombre;
    private String snombre;
    private String papellido;
    private String sapellido;
    private LocalDate fecha_nac;
    private int id_pais;
    
    public Entrenador() {
        this.pnombre = "";
        this.snombre = "";
        this.papellido = "";
        this.sapellido = "";
        this.fecha_nac = null;
        this.id_pais = 0;
    }

    public int getIdEntrenador() {
        return idEntrenador;
    }

    public void setIdEntrenador(int idEntrenador) {
        this.idEntrenador = idEntrenador;
    }

    public String getPnombre() {
        return pnombre;
    }

    public void setPnombre(String pnombre) {
        this.pnombre = pnombre;
    }

    public String getSnombre() {
        return snombre;
    }

    public void setSnombre(String snombre) {
        this.snombre = snombre;
    }

    public String getPapellido() {
        return papellido;
    }

    public void setPapellido(String papellido) {
        this.papellido = papellido;
    }

    public String getSapellido() {
        return sapellido;
    }

    public void setSapellido(String sapellido) {
        this.sapellido = sapellido;
    }

    public LocalDate getFecha_nac() {
        return fecha_nac;
    }

    public void setFecha_nac(LocalDate fecha_nac) {
        this.fecha_nac = fecha_nac;
    }

    public int getId_pais() {
        return id_pais;
    }

    public void setId_pais(int id_pais) {
        this.id_pais = id_pais;
    }

    @Override
    public String toString() {
        return "Entrenador [idEntrenador=" + idEntrenador + ", pnombre=" + pnombre + ", snombre=" + snombre
                + ", papellido=" + papellido + ", sapellido=" + sapellido + ", fechaNac=" + fecha_nac + ", id_pais="
                + id_pais + "]";
    }
}
