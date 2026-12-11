/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.mycompany.modelo;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Table;

/**
 *
 * @author PC06
 */

@Entity
@Table(name = "secretariado")
public class Secretariado extends Empleado{
    @Column(name = "anios_experiencia", nullable = false)
    private int aniosExperiencia;

    public Secretariado(){}
    
    public Secretariado(int aniosExperiencia, String nombre, String apellidos, String telefono, String email, String nifnie, String direccion) {
        super(nombre, apellidos, telefono, email, nifnie, direccion);
        this.aniosExperiencia = aniosExperiencia;
    }

    public int getAniosExperiencia() {
        return aniosExperiencia;
    }

    public void setAniosExperiencia(int aniosExperiencia) {
        this.aniosExperiencia = aniosExperiencia;
    }

    @Override
    public String toString() {
        return "Secretariado{" + super.toString() + ", aniosExperiencia=" + aniosExperiencia + '}';
    }
    
    
    
}
