package com.rnfc.monolito.agencia.model;

import java.util.List;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonPropertyOrder;

import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.OneToMany;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

@Entity
@JsonPropertyOrder({
    "idAgencia",
    "nombreAgencia",
    "nacionalidad"
})
public class Agencia {

    @Id
    @GeneratedValue(strategy=GenerationType.IDENTITY)
    private Integer idAgencia;

    @NotBlank(message = "El nombre de la agencia no puede estar vacío")
    private String  nombreAgencia;

    @NotNull(message = "La nacionalidad de la agencia no puede estar vacía")
    private Integer nacionalidad;

    @OneToMany(mappedBy="idAgencia")
    @JsonIgnore
    private List<Contrato> Contratos;


    public Agencia() {
        this.nombreAgencia = "";
        this.nacionalidad = 0;
    }

    
    public Integer getIdAgencia() {
        return idAgencia;
    }

    public void setIdAgencia(Integer idAgencia) {
        this.idAgencia = idAgencia;
    }

    public String getNombreAgencia() {
        return nombreAgencia;
    }

    public void setNombreAgencia(String nombreAgencia) {
        this.nombreAgencia = nombreAgencia;
    }

    public Integer getNacionalidad() {
        return nacionalidad;
    }

    public void setNacionalidad(Integer nacionalidad) {
        this.nacionalidad = nacionalidad;
    }


    public List<Contrato> getContratos() {
        return Contratos;
    }


    public void setContratos(List<Contrato> contratos) {
        Contratos = contratos;
    }
    
    

}

