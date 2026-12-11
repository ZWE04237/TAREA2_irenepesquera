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

/**
 *
 * @author PC06
 */

@Entity
@Table(name = "historial_alergia")
public class HistorialAlergia {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_historial_alergia", updatable = false, nullable = false)
    private Long idHistorialAlergia;
    
    @Column(name = "id_historial", nullable = false)
    private Long idHistorial;
    
    @Column(name = "id_alergia", nullable = false)
    private Long idAlergia;

    public HistorialAlergia(Long idHistorialAlergia, Long idHistorial, Long idAlergia) {
        this.idHistorialAlergia = idHistorialAlergia;
        this.idHistorial = idHistorial;
        this.idAlergia = idAlergia;
    }

    public Long getIdHistorialAlergia() {
        return idHistorialAlergia;
    }

    public void setIdHistorialAlergia(Long idHistorialAlergia) {
        this.idHistorialAlergia = idHistorialAlergia;
    }

    public Long getIdHistorial() {
        return idHistorial;
    }

    public void setIdHistorial(Long idHistorial) {
        this.idHistorial = idHistorial;
    }

    public Long getIdAlergia() {
        return idAlergia;
    }

    public void setIdAlergia(Long idAlergia) {
        this.idAlergia = idAlergia;
    }

    @Override
    public String toString() {
        return "HistorialAlergia{" + "idHistorialAlergia=" + idHistorialAlergia + ", idHistorial=" + idHistorial + ", idAlergia=" + idAlergia + '}';
    }
    
    
    
    
}
