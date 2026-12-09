/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.mycompany.modelo;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import java.util.ArrayList;

/**
 *
 * @author PC06
 */

@Entity
@Table(name = "historial")
public class Historial {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "num_historial", updatable = false, nullable = false)
    private Long numHistorial;
    private String descripcion;
    private Long idPaciente;
    private ArrayList<Alergia> alergias = new ArrayList<>(); // Puede ser 0

    public Historial(){}
    
    public Historial(Long numHistorial, String descripcion) {
        this.numHistorial = numHistorial;
        this.descripcion = descripcion;
    }

    public Long getNumHistorial() {
        return numHistorial;
    }

    public void setNumHistorial(Long numHistorial) {
        this.numHistorial = numHistorial;
    }

    public String getDescripcion() {
        return descripcion;
    }

    public void setDescripcion(String descripcion) {
        this.descripcion = descripcion;
    }

    public Long getIdPaciente() {
        return idPaciente;
    }

    public void setIdPaciente(Long idPaciente) {
        this.idPaciente = idPaciente;
    }

    public ArrayList<Alergia> getAlergias() {
        return alergias;
    }

    public void setAlergias(ArrayList<Alergia> alergias) {
        this.alergias = alergias;
    }

    @Override
    public String toString() {
        return "Historial{" + "numHistorial=" + numHistorial + ", descripcion=" + descripcion + ", idPaciente=" + idPaciente + ", alergias=" + alergias + '}';
    }
}
