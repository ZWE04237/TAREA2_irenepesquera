/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.mycompany.dao;

import java.io.IOException;
import java.io.InputStream;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.util.Properties;

/**
 *
 * @author irene
 */
public class ConexionBD {

    private static final String FICHERO_PROPIEDADES = "/bd.properties";
    private static Connection conexion;

    public static Connection getConexion() throws SQLException {
        if (conexion == null || conexion.isClosed()) {
            Properties propiedades = cargarPropiedades();
            conexion = DriverManager.getConnection(propiedades.getProperty("bd.url"),
                    propiedades.getProperty("bd.usuario"), propiedades.getProperty("bd.password", ""));
        }
        return conexion;
    }

    public static void cerrarConexion() {
        try {
            if (conexion != null && !conexion.isClosed()) {
                conexion.close();
            }
        } catch (SQLException e) {
            System.out.println("Error al cerrar conexión con la base de datos");
        } finally {
            conexion = null;
        }
    }

    private static Properties cargarPropiedades() throws SQLException {
        Properties propiedades = new Properties();
        try (InputStream is = ConexionBD.class.getResourceAsStream(FICHERO_PROPIEDADES)) {
            if (is == null) {
                throw new SQLException("No se encuentra el fichero " + FICHERO_PROPIEDADES);
            }
            propiedades.load(is);
        } catch (IOException e) {
            throw new SQLException("No se pudo leer el fichero " + FICHERO_PROPIEDADES, e);
        }
        return propiedades;
    }
}
