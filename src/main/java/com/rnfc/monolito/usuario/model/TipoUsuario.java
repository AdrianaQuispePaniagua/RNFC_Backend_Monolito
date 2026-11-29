package com.rnfc.monolito.usuario.model;

import java.util.ArrayList;
import java.util.List;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonPropertyOrder;

import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.OneToMany;
import jakarta.validation.constraints.NotBlank;

@Entity
@JsonPropertyOrder({
    "idTipoUsuario",
    "nombre"
})
public class TipoUsuario {
    @Id
    @GeneratedValue(strategy=GenerationType.IDENTITY)
    private Integer idTipoUsuario;

    @NotBlank(message = "El nombre del tipo de usuario es obligatorio")
    private String nombre;

    @OneToMany(mappedBy = "idTipoUsuario")
    @JsonIgnore
    private List<Usuario> usuarios;

    public TipoUsuario() {
        this.idTipoUsuario = 0;
        this.nombre = "";
        this.usuarios = new ArrayList<>();
    }

    public Integer getIdTipoUsuario() {
        return idTipoUsuario;
    }

    public void setIdTipoUsuario(Integer idTipoUsuario) {
        this.idTipoUsuario = idTipoUsuario;
    }

    public String getNombre() {
        return nombre;
    }

    public void setNombre(String nombre) {
        this.nombre = nombre;
    }

    public List<Usuario> getUsuarios() {
        return usuarios;
    }

    public void setUsuarios(List<Usuario> usuarios) {
        this.usuarios = usuarios;
    }


    
    

}

