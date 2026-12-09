/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.mycompany.modelo;

import jakarta.persistence.Entity;
import jakarta.persistence.Table;

/**
 *
 * @author PC06
 */

@Entity
@Table(name = "especialidad")
public enum Especialidades {
    ODONTOLOGIA, FISIOTERAPIA, GINECOLOGIA, CIRUGIA_PLASTICA, DIGESTIVO, CIRUGIA_PEDIATRICA, RADIOLOGIA, GERIATRIA
}   
