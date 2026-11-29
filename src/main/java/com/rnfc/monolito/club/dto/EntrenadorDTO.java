package com.rnfc.monolito.club.dto;

public class EntrenadorDTO {
    private int idEntrenador;
    private String pnombre;
    private String papellido;

    public EntrenadorDTO() {
        this.idEntrenador = 0;
        this.pnombre = "";
        this.papellido = "";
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

    public String getPapellido() {
        return papellido;
    }

    public void setPapellido(String papellido) {
        this.papellido = papellido;
    }

    @Override
    public String toString() {
        return "EntrenadorDTO [idEntrenador=" + idEntrenador + ", pnombre=" + pnombre + ", papellido=" + papellido
                + "]";
    }
}
