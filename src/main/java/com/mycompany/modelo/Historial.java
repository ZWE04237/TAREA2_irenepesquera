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
import jakarta.persistence.JoinColumn;
import jakarta.persistence.OneToOne;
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
    
    @Column(nullable = false, length = 500)
    private String descripcion;
    
    @Column(name = "id_paciente", nullable = false, unique = true)
    private Long idPaciente;

    @OneToOne
    @JoinColumn(name = "id_paciente", insertable = false, updatable = false)
    private Paciente paciente;
    
    private ArrayList<Alergia> alergias = new ArrayList<>();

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

    public Paciente getPaciente() {
        return paciente;
    }

    public void setPaciente(Paciente paciente) {
        this.paciente = paciente;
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
