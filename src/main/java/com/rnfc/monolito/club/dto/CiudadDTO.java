package com.rnfc.monolito.club.dto;


public class CiudadDTO {
    private int id_ciudad;
    private String nombre;

    public CiudadDTO() {
        this.id_ciudad = 0;
        this.nombre ="";
    }

    public int getId_ciudad() {
        return id_ciudad;
    }

    public void setId_ciudad(int id_ciudad) {
        this.id_ciudad = id_ciudad;
    }

    public String getNombre() {
        return nombre;
    }

    public void setNombre(String nombre) {
        this.nombre = nombre;
    }

    @Override
    public String toString() {
        return "CiudadDTO [id_ciudad=" + id_ciudad + ", nombre=" + nombre + "]";
    }   

}
