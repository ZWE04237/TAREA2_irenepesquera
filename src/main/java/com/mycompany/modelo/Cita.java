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
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

/**
 *
 * @author PC06
 */

@Entity
@Table(name = "cita")
public abstract class Cita {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id", updatable = false, nullable = false)
    protected Long id;
    protected LocalDateTime fechaHora;
    protected String anotaciones;
    protected Long idTratamiento;
    public static final DateTimeFormatter FORMATO = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm");

    public Cita(){}

    public Cita(Long id, LocalDateTime fechaHora, String anotaciones) {
        this.id = id;
        this.fechaHora = fechaHora;
        this.anotaciones = anotaciones;
    }    

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public LocalDateTime getFechaHora() {
        return fechaHora;
    }

    public void setFechaHora(LocalDateTime fechaHora) {
        this.fechaHora = fechaHora;
    }

    public String getAnotaciones() {
        return anotaciones;
    }

    public void setAnotaciones(String anotaciones) {
        this.anotaciones = anotaciones;
    }

    public Long getIdTratamiento() {
        return idTratamiento;
    }

    public void setIdTratamiento(Long idTratamiento) {
        this.idTratamiento = idTratamiento;
    }

    public String getFechaHoraFormateada() {
        return fechaHora == null ? "" : fechaHora.format(FORMATO);
    }

    @Override
    public String toString() {
        return "Cita{" + "id=" + id + ", fechaHora=" + getFechaHoraFormateada() + ", anotaciones=" + anotaciones + ", idTratamiento=" + idTratamiento + '}';
    }
}
