package com.rnfc.monolito.jugador.model;

import com.fasterxml.jackson.annotation.JsonIncludeProperties;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.OneToOne;
import jakarta.persistence.Table;

/**
 * Datos de perfil de un jugador que no son parte de su ficha básica:
 * foto, biografía corta y fuente. Se cargan desde Wikipedia (ver WikipediaSeeder) o desde el
 * panel del gestor (PUT /api/jugadores/{id}/perfil).
 * Si hay foto, su autor y licencia se deben mostrar junto a la imagen.
 */
@Entity
@Table(name = "perfil_jugador")
public class PerfilJugador {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer idPerfil;

    @OneToOne
    @JoinColumn(name = "id_jugador", nullable = false, unique = true)
    @JsonIncludeProperties("idJugador")
    private Jugador jugador;

    @Column(length = 200)
    private String nombreCompleto;

    @Column(length = 100)
    private String apodo;

    @Column(length = 200)
    private String lugarNacimiento;

    private Integer pesoKg;

    // Posición tal como la describe la fuente (ej. "Lateral izquierdo")
    @Column(length = 100)
    private String posicionDetalle;

    @Column(length = 200)
    private String debut;

    private Integer golesEnClubes;

    @Column(length = 2000)
    private String resumen;

    @Column(length = 1000)
    private String fotoUrl;

    @Column(length = 1000)
    private String fotoMiniaturaUrl;

    @Column(length = 300)
    private String fotoAutor;

    @Column(length = 100)
    private String fotoLicencia;

    @Column(length = 300)
    private String fotoUrlLicencia;

    // Página del archivo en Wikimedia Commons
    @Column(length = 1000)
    private String fotoPagina;

    @Column(length = 500)
    private String wikipediaUrl;

    @Column(length = 100)
    private String fuente;

    // Licencia de los textos y datos del perfil (ej. "CC BY-SA 4.0")
    @Column(length = 50)
    private String licencia;

    public Integer getIdPerfil() {
        return idPerfil;
    }

    public void setIdPerfil(Integer idPerfil) {
        this.idPerfil = idPerfil;
    }

    public Jugador getJugador() {
        return jugador;
    }

    public void setJugador(Jugador jugador) {
        this.jugador = jugador;
    }

    public String getNombreCompleto() {
        return nombreCompleto;
    }

    public void setNombreCompleto(String nombreCompleto) {
        this.nombreCompleto = nombreCompleto;
    }

    public String getApodo() {
        return apodo;
    }

    public void setApodo(String apodo) {
        this.apodo = apodo;
    }

    public String getLugarNacimiento() {
        return lugarNacimiento;
    }

    public void setLugarNacimiento(String lugarNacimiento) {
        this.lugarNacimiento = lugarNacimiento;
    }

    public Integer getPesoKg() {
        return pesoKg;
    }

    public void setPesoKg(Integer pesoKg) {
        this.pesoKg = pesoKg;
    }

    public String getPosicionDetalle() {
        return posicionDetalle;
    }

    public void setPosicionDetalle(String posicionDetalle) {
        this.posicionDetalle = posicionDetalle;
    }

    public String getDebut() {
        return debut;
    }

    public void setDebut(String debut) {
        this.debut = debut;
    }

    public Integer getGolesEnClubes() {
        return golesEnClubes;
    }

    public void setGolesEnClubes(Integer golesEnClubes) {
        this.golesEnClubes = golesEnClubes;
    }

    public String getResumen() {
        return resumen;
    }

    public void setResumen(String resumen) {
        this.resumen = resumen;
    }

    public String getFotoUrl() {
        return fotoUrl;
    }

    public void setFotoUrl(String fotoUrl) {
        this.fotoUrl = fotoUrl;
    }

    public String getFotoMiniaturaUrl() {
        return fotoMiniaturaUrl;
    }

    public void setFotoMiniaturaUrl(String fotoMiniaturaUrl) {
        this.fotoMiniaturaUrl = fotoMiniaturaUrl;
    }

    public String getFotoAutor() {
        return fotoAutor;
    }

    public void setFotoAutor(String fotoAutor) {
        this.fotoAutor = fotoAutor;
    }

    public String getFotoLicencia() {
        return fotoLicencia;
    }

    public void setFotoLicencia(String fotoLicencia) {
        this.fotoLicencia = fotoLicencia;
    }

    public String getFotoUrlLicencia() {
        return fotoUrlLicencia;
    }

    public void setFotoUrlLicencia(String fotoUrlLicencia) {
        this.fotoUrlLicencia = fotoUrlLicencia;
    }

    public String getFotoPagina() {
        return fotoPagina;
    }

    public void setFotoPagina(String fotoPagina) {
        this.fotoPagina = fotoPagina;
    }

    public String getWikipediaUrl() {
        return wikipediaUrl;
    }

    public void setWikipediaUrl(String wikipediaUrl) {
        this.wikipediaUrl = wikipediaUrl;
    }

    public String getFuente() {
        return fuente;
    }

    public void setFuente(String fuente) {
        this.fuente = fuente;
    }

    public String getLicencia() {
        return licencia;
    }

    public void setLicencia(String licencia) {
        this.licencia = licencia;
    }
}
