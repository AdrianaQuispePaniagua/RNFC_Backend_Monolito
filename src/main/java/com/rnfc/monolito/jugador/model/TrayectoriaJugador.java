package com.rnfc.monolito.jugador.model;

import com.fasterxml.jackson.annotation.JsonIncludeProperties;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;

/**
 * Un paso en la carrera de un jugador: club y años. El club va como texto porque
 * muchos son extranjeros o de otras divisiones y no están en la tabla de clubes.
 */
@Entity
@Table(name = "trayectoria_jugador")
public class TrayectoriaJugador {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer idTrayectoria;

    @ManyToOne
    @JoinColumn(name = "id_jugador", nullable = false)
    @JsonIncludeProperties("idJugador")
    private Jugador jugador;

    // Orden cronológico dentro de la carrera (0 = primer club)
    private Integer orden;

    @Column(length = 150)
    private String club;

    private Integer anioDesde;

    // null si sigue en el club
    private Integer anioHasta;

    private Boolean actual;

    private Boolean prestamo;

    public Integer getIdTrayectoria() {
        return idTrayectoria;
    }

    public void setIdTrayectoria(Integer idTrayectoria) {
        this.idTrayectoria = idTrayectoria;
    }

    public Jugador getJugador() {
        return jugador;
    }

    public void setJugador(Jugador jugador) {
        this.jugador = jugador;
    }

    public Integer getOrden() {
        return orden;
    }

    public void setOrden(Integer orden) {
        this.orden = orden;
    }

    public String getClub() {
        return club;
    }

    public void setClub(String club) {
        this.club = club;
    }

    public Integer getAnioDesde() {
        return anioDesde;
    }

    public void setAnioDesde(Integer anioDesde) {
        this.anioDesde = anioDesde;
    }

    public Integer getAnioHasta() {
        return anioHasta;
    }

    public void setAnioHasta(Integer anioHasta) {
        this.anioHasta = anioHasta;
    }

    public Boolean getActual() {
        return actual;
    }

    public void setActual(Boolean actual) {
        this.actual = actual;
    }

    public Boolean getPrestamo() {
        return prestamo;
    }

    public void setPrestamo(Boolean prestamo) {
        this.prestamo = prestamo;
    }
}
