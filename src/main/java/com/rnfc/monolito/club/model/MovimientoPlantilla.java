package com.rnfc.monolito.club.model;



import java.time.LocalDate;

import com.fasterxml.jackson.annotation.JsonFormat;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;

@Entity
public class MovimientoPlantilla {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private int id_movimiento;

    @ManyToOne
    @JoinColumn(name = "id_club")
    private Club club;

    private String tipo_movimiento;
    @JsonFormat(pattern = "yyyy-MM-dd")
    private LocalDate anno_temporada;
    @JsonFormat(pattern = "yyyy-MM-dd")
    private LocalDate fecha_movimiento;
    private int id_jugador;

    public MovimientoPlantilla() {
        this.club = new Club();
        this.id_movimiento = 0;
        this.tipo_movimiento = "";
        this.anno_temporada = null;
        this.fecha_movimiento = null;
        this.id_jugador = 0;
    }

    public int getId_movimiento() {
        return id_movimiento;
    }

    public void setId_movimiento(int id_movimiento) {
        this.id_movimiento = id_movimiento;
    }

    public Club getClub() {
        return club;
    }

    public void setClub(Club club) {
        this.club = club;
    }

    public String getTipo_movimiento() {
        return tipo_movimiento;
    }

    public void setTipo_movimiento(String tipo_movimiento) {
        this.tipo_movimiento = tipo_movimiento;
    }

    public LocalDate getAnno_temporada() {
        return anno_temporada;
    }

    public void setAnno_temporada(LocalDate anno_temporada) {
        this.anno_temporada = anno_temporada;
    }

    public LocalDate getFecha_movimiento() {
        return fecha_movimiento;
    }

    public void setFecha_movimiento(LocalDate fecha_movimiento) {
        this.fecha_movimiento = fecha_movimiento;
    }

    public int getId_jugador() {
        return id_jugador;
    }

    public void setId_jugador(int id_jugador) {
        this.id_jugador = id_jugador;
    }
}
