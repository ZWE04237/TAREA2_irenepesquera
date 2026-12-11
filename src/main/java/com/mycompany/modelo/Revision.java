/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.mycompany.modelo;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Table;
import java.time.LocalDateTime;

/**
 *
 * @author PC06
 */

@Entity
@Table(name = "revision")
public class Revision extends Cita{
    @Column(name = "id_enfermero")
    private Long idEnfermero; // anotación

    public Revision(){}

    public Revision(Long id, LocalDateTime fechaHora, String anotaciones) {
        super(id, fechaHora, anotaciones);
    }

    public Long getIdEnfermero() {
        return idEnfermero;
    }

    public void setIdEnfermero(Long idEnfermero) {
        this.idEnfermero = idEnfermero;
    }

    @Override
    public String toString() {
        return "Revision{" + super.toString() + ", idEnfermero=" + idEnfermero + '}';
    }
}
