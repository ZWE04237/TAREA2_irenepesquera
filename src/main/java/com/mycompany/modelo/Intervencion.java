/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.mycompany.modelo;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Table;
import java.time.LocalDateTime;
import java.util.HashSet;
import java.util.Set;

/**
 *
 * @author PC06
 */

@Entity
@Table(name = "intervencion")
public class Intervencion extends Cita{
    @Column(nullable = false)
    private int duracion; //minutos
    
    @Column(name = "id_enfermero", nullable = false)
    private Long idEnfermero; // siempre 1
    
    private Set<Long> idCirujanos = new HashSet<>(); // 1 o 2

    public Intervencion(){}

    public Intervencion(Long id, LocalDateTime fechaHora, String anotaciones, int duracion) {
        super(id, fechaHora, anotaciones);
        this.duracion = duracion;
    }

    public int getDuracion() {
        return duracion;
    }

    public void setDuracion(int duracion) {
        this.duracion = duracion;
    }

    public Long getIdEnfermero() {
        return idEnfermero;
    }

    public void setIdEnfermero(Long idEnfermero) {
        this.idEnfermero = idEnfermero;
    }

    public Set<Long> getIdCirujanos() {
        return idCirujanos;
    }

    public void setIdCirujanos(Set<Long> idCirujanos) {
        this.idCirujanos = idCirujanos;
    }

    @Override
    public String toString() {
        return "Intervencion{" + super.toString() + ", duracion=" + duracion + ", idEnfermero=" + idEnfermero + ", idCirujanos=" + idCirujanos + '}';
    }
}
