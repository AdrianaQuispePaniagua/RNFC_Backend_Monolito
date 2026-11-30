package com.rnfc.monolito.jugador.model;

import java.time.LocalDate;
import java.time.LocalDateTime;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.fasterxml.jackson.annotation.JsonProperty;
import com.fasterxml.jackson.annotation.JsonPropertyOrder;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

@Entity
@JsonPropertyOrder({
    "idJugador",
    "pNombre",
    "sNombre",
    "pApellido",
    "sApellido",
    "fechaNac",
    "idNacionalidad",
    "alturaM",
    "pieDominante",
    "posicionJugador",
    "idClubActual",
    "dorsal",
    "fechaRegistro",
    "emailCreador",
    "codigo"
})
public class Jugador {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer idJugador;
    
    @JsonProperty("pNombre")
    @NotBlank(message = "El primer nombre no puede estar vacío")
    private String pNombre;
    
    @JsonProperty("sNombre")
    private String sNombre;
    
    @JsonProperty("pApellido")
    @NotBlank(message = "El primer apellido no puede estar vacío")
    private String pApellido;
    
    @JsonProperty("sApellido")
    private String sApellido;
    
    @JsonFormat(pattern = "dd-MM-yyyy")
    private LocalDate fechaNac;
    
    @NotNull(message = "La nacionalidad no puede estar vacía")
    private Integer idNacionalidad;
    
    private Double alturaM;
    
    @NotNull(message = "El club actual no puede estar vacío")
    private Integer idClubActual;
    
    @JsonFormat(pattern = "dd-MM-yyyy HH:mm:ss")
    private LocalDateTime fechaRegistro;

    @JsonProperty("emailCreador")
    private String emailCreador;

    @ManyToOne
    @JoinColumn(name = "id_pie_dominante")
    @NotNull(message = "El pie dominante no puede ser nulo")
    private PieDominante pieDominante;

    @ManyToOne
    @JoinColumn(name = "id_posicion_jugador")
    @NotNull(message = "La posición del jugador no puede ser nula")
    private PosicionJugador posicionJugador;

    private Integer dorsal;

    // Clave estable de los jugadores cargados por seed (ej. "gustavo-gotti").
    // Permite volver a cargar los datos sin duplicar; queda null en los creados a mano
    @Column(unique = true, length = 150)
    private String codigo;

    public Jugador() {
        this.pNombre = "";
        this.sNombre = "";
        this.pApellido = "";
        this.sApellido = "";
        this.fechaNac = null;
        this.idNacionalidad = null;
        this.alturaM = 0.0;
        this.idClubActual = null;
        this.fechaRegistro = LocalDateTime.now();
        this.emailCreador = "";
    }

    public Integer getIdJugador() {
        return idJugador;
    }

    public void setIdJugador(Integer idJugador) {
        this.idJugador = idJugador;
    }

    public String getpNombre() {
        return pNombre;
    }

    public void setpNombre(String pNombre) {
        this.pNombre = pNombre;
    }

    public String getsNombre() {
        return sNombre;
    }

    public void setsNombre(String sNombre) {
        this.sNombre = sNombre;
    }

    public String getpApellido() {
        return pApellido;
    }

    public void setpApellido(String pApellido) {
        this.pApellido = pApellido;
    }

    public String getsApellido() {
        return sApellido;
    }

    public void setsApellido(String sApellido) {
        this.sApellido = sApellido;
    }

    public LocalDate getFechaNac() {
        return fechaNac;
    }

    public void setFechaNac(LocalDate fechaNac) {
        this.fechaNac = fechaNac;
    }

    public Integer getIdNacionalidad() {
        return idNacionalidad;
    }

    public void setIdNacionalidad(Integer idNacionalidad) {
        this.idNacionalidad = idNacionalidad;
    }

    public Double getAlturaM() {
        return alturaM;
    }

    public void setAlturaM(Double alturaM) {
        this.alturaM = alturaM;
    }

    public Integer getIdClubActual() {
        return idClubActual;
    }

    public void setIdClubActual(Integer idClubActual) {
        this.idClubActual = idClubActual;
    }

    public LocalDateTime getFechaRegistro() {
        return fechaRegistro;
    }

    public void setFechaRegistro(LocalDateTime fechaRegistro) {
        this.fechaRegistro = fechaRegistro;
    }

    public PieDominante getPieDominante() {
        return pieDominante;
    }

    public void setPieDominante(PieDominante pieDominante) {
        this.pieDominante = pieDominante;
    }

    public PosicionJugador getPosicionJugador() {
        return posicionJugador;
    }

    public void setPosicionJugador(PosicionJugador posicionJugador) {
        this.posicionJugador = posicionJugador;
    }

     public String getEmailCreador() {
        return emailCreador;
    }

    public void setEmailCreador(String emailCreador) {
        this.emailCreador = emailCreador;
    }

    public Integer getDorsal() {
        return dorsal;
    }

    public void setDorsal(Integer dorsal) {
        this.dorsal = dorsal;
    }

    public String getCodigo() {
        return codigo;
    }

    public void setCodigo(String codigo) {
        this.codigo = codigo;
    }


}
