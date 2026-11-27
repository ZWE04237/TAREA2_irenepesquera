/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.mycompany.servicios;

import com.mycompany.dao.EmpleadoDAO;
import com.mycompany.modelo.Empleado;
import java.sql.SQLException;

/**
 *
 * @author irene
 */
public class EmpleadoServicio {
    private static final EmpleadoDAO empleadoDAO = new EmpleadoDAO();

    public static void registrar(Empleado empleado) throws SQLException {
        empleadoDAO.insertar(empleado);
    }

    public static boolean existeNifnie(String nifnie) throws SQLException {
        return empleadoDAO.existeNifnie(nifnie);
    }

    public static Empleado verFicha(String usuario) throws SQLException {
        return empleadoDAO.buscarPorUsuario(usuario);
    }
}
