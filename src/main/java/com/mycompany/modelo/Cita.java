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
import jakarta.persistence.ManyToOne;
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
    
    @Column(name = "fecha_hora", nullable = false)
    protected LocalDateTime fechaHora;
    
    @Column(columnDefinition = "TEXT") //si no, asigna por defecto varchar(255)
    protected String anotaciones;
    
    @Column(name = "id_tratamiento", nullable = false)
    protected Long idTratamiento;

    @ManyToOne
    @JoinColumn(name = "id_tratamiento", insertable = false, updatable = false)
    protected Tratamiento tratamiento;
    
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

    public Tratamiento getTratamiento() {
        return tratamiento;
    }

    public void setTratamiento(Tratamiento tratamiento) {
        this.tratamiento = tratamiento;
    }

    public String getFechaHoraFormateada() {
        return fechaHora == null ? "" : fechaHora.format(FORMATO);
    }

    @Override
    public String toString() {
        return "Cita{" + "id=" + id + ", fechaHora=" + getFechaHoraFormateada() + ", anotaciones=" + anotaciones + ", idTratamiento=" + idTratamiento + '}';
    }
}
