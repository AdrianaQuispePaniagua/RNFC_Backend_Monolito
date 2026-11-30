package com.rnfc.monolito.club.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;

@Entity
public class Club {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private int id_club;

    private String nombre;
    private String nombre_estadio;
    private int id_ciudad;
    private int id_entrenador;

    // Clave estable de los clubes cargados por seed (ej. "club-de-deportes-cobreloa");
    // queda null en los creados a mano
    @Column(unique = true, length = 150)
    private String codigo;

    public Club() {
        this.nombre = "";
        this.nombre_estadio = "";
        this.id_ciudad = 0;
        this.id_entrenador = 0;
    }

    public int getId_club() {
        return id_club;
    }

    public void setId_club(int id_club) {
        this.id_club = id_club;
    }

    public String getNombre() {
        return nombre;
    }

    public void setNombre(String nombre) {
        this.nombre = nombre;
    }

    public String getNombre_estadio() {
        return nombre_estadio;
    }

    public void setNombre_estadio(String nombre_estadio) {
        this.nombre_estadio = nombre_estadio;
    }

    public int getId_ciudad() {
        return id_ciudad;
    }

    public void setId_ciudad(int id_ciudad) {
        this.id_ciudad = id_ciudad;
    }

    public int getId_entrenador() {
        return id_entrenador;
    }

    public void setId_entrenador(int id_entrenador) {
        this.id_entrenador = id_entrenador;
    }

    public String getCodigo() {
        return codigo;
    }

    public void setCodigo(String codigo) {
        this.codigo = codigo;
    }

    @Override
    public String toString() {
        return "Club [id_club=" + id_club + ", nombre=" + nombre + ", nombre_estadio=" + nombre_estadio + ", id_ciudad="
                + id_ciudad + ", id_entrenador=" + id_entrenador + "]";
    }
}
