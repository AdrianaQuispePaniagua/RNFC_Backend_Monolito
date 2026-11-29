package com.rnfc.monolito.club.model;

import java.time.LocalDate;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.fasterxml.jackson.annotation.JsonProperty;
import jakarta.persistence.*;

@Entity
public class Palmares {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private int id_palmares;   

    @ManyToOne
    @JoinColumn(name = "id_club")
    private Club club;

    @JsonProperty("nombre_titulo")
    private String nombreTitulo;
    @JsonFormat(pattern = "yyyy-MM-dd")
    private LocalDate anno;
    private String tipo;
    
    public Palmares() {
        this.id_palmares = 0;
        this.nombreTitulo = "";
        this.anno = null;
        this.tipo = "";
        this.club = new Club();
    }

    public int getId_palmares() {
        return id_palmares;
    }

    public void setId_palmares(int id_palmares) {
        this.id_palmares = id_palmares;
    }

    public Club getClub() {
        return club;
    }

    public void setClub(Club club) {
        this.club = club;
    }

    public String getNombreTitulo() {
        return nombreTitulo;
    }

    public void setNombreTitulo(String nombreTitulo) {
        this.nombreTitulo = nombreTitulo;
    }

    public LocalDate getAnno() {
        return anno;
    }

    public void setAnno(LocalDate anno) {
        this.anno = anno;
    }

    public String getTipo() {
        return tipo;
    }

    public void setTipo(String tipo) {
        this.tipo = tipo;
    }
}
