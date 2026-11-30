package com.rnfc.monolito.clasificacionliga.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;

@Entity
public class ClasificacionLiga {

        @Id
        @GeneratedValue(strategy = GenerationType.IDENTITY)
        private Integer idClasificacion;

        @NotNull(message = "El ID de la competición no puede estar vacío")
        @Min(value = 1, message = "El ID de la competición debe ser un número positivo")
        private Integer idCompeticion;

        @NotNull(message = "El ID del club no puede estar vacío")
        @Min(value = 1, message = "El ID del club debe ser un número positivo")
        private Integer idClub;

        private Integer puntos;
        private Integer partidosJugados;
        private Integer partidosGanados;
        private Integer partidosEmpatados;
        private Integer partidosPerdidos;
        private Integer golesAFavor;
        private Integer golesEnContra;
        private Integer diferenciaGoles;

        @NotNull(message = "La jornada actual no puede estar vacía")
        @Min(value = 0, message = "La jornada actual debe ser igual o mayor a 0")
        private Integer jornadaActual;

        // Tabla a la que pertenece la fila cuando la competición tiene varias
        // ("Zona Norte", "Liguilla de Ascenso", "Grupo A"...); null si es tabla única
        @Column(length = 100)
        private String grupo;

        public ClasificacionLiga() {
            this.idClasificacion = 0;
            this.idCompeticion = 0;
            this.idClub = 0;
            this.puntos = 0;
            this.partidosJugados = 0;
            this.partidosGanados = 0;
            this.partidosEmpatados = 0;
            this.partidosPerdidos = 0;
            this.golesAFavor = 0;
            this.golesEnContra = 0;
            this.diferenciaGoles = 0;
            this.jornadaActual = 0;
        }

        public int getIdClasificacion() {
            return idClasificacion;
        }

        public void setIdClasificacion(int idClasificacion) {
            this.idClasificacion = idClasificacion;
        }

        public int getIdCompeticion() {
            return idCompeticion;
        }

        public void setIdCompeticion(int idCompeticion) {
            this.idCompeticion = idCompeticion;
        }

        public int getIdClub() {
            return idClub;
        }

        public void setIdClub(int idClub) {
            this.idClub = idClub;
        }

        public int getPuntos() {
            return puntos;
        }

        public void setPuntos(int puntos) {
            this.puntos = puntos;
        }

        public int getPartidosJugados() {
            return partidosJugados;
        }

        public void setPartidosJugados(int partidosJugados) {
            this.partidosJugados = partidosJugados;
        }

        public int getPartidosGanados() {
            return partidosGanados;
        }

        public void setPartidosGanados(int partidosGanados) {
            this.partidosGanados = partidosGanados;
        }

        public int getPartidosEmpatados() {
            return partidosEmpatados;
        }

        public void setPartidosEmpatados(int partidosEmpatados) {
            this.partidosEmpatados = partidosEmpatados;
        }

        public int getPartidosPerdidos() {
            return partidosPerdidos;
        }

        public void setPartidosPerdidos(int partidosPerdidos) {
            this.partidosPerdidos = partidosPerdidos;
        }

        public int getGolesAFavor() {
            return golesAFavor;
        }

        public void setGolesAFavor(int golesAFavor) {
            this.golesAFavor = golesAFavor;
        }

        public int getGolesEnContra() {
            return golesEnContra;
        }

        public void setGolesEnContra(int golesEnContra) {
            this.golesEnContra = golesEnContra;
        }

        public int getDiferenciaGoles() {
            return diferenciaGoles;
        }

        public void setDiferenciaGoles(int diferenciaGoles) {
            this.diferenciaGoles = diferenciaGoles;
        }

        public int getJornadaActual() {
            return jornadaActual;
        }

        public void setJornadaActual(int jornadaActual) {
            this.jornadaActual = jornadaActual;
        }

        public String getGrupo() {
            return grupo;
        }

        public void setGrupo(String grupo) {
            this.grupo = grupo;
        }

        
        
}