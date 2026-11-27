/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.mycompany.servicios;

import com.mycompany.dao.ConexionBD;
import com.mycompany.dao.EmpleadoDAO;
import com.mycompany.modelo.Cirujano;
import com.mycompany.modelo.Empleado;
import com.mycompany.modelo.Enfermeria;
import com.mycompany.modelo.SesionUsuario;
import com.mycompany.modelo.SesionUsuario.TipoUsuario;
import java.io.FileInputStream;
import java.io.IOException;
import java.sql.SQLException;
import java.util.Properties;

/**
 *
 * @author irene
 */
public class AutenticacionServicio {

    static String RUTA_PROPIEDADES = "src\\main\\resources\\application.properties";
    private static final EmpleadoDAO empleadoDAO = new EmpleadoDAO();
    private static SesionUsuario sesion;

    public static SesionUsuario login(String usuario, String contrasenia) throws IOException, SQLException {
        // Primero admin
        Properties propiedades = cargarPropiedades();
        if (usuario.equals(propiedades.getProperty("admin.usuario"))
                && contrasenia.equals(propiedades.getProperty("admin.password"))) {
            return sesion = new SesionUsuario(usuario, "Administrador", TipoUsuario.ADMIN);
        }

        // Resto de perfiles
        Empleado empleado = empleadoDAO.buscarEmpleado(usuario, contrasenia);
        if (empleado == null) {
            return null;
        }
        return sesion = new SesionUsuario(usuario, empleado.getNombre() + " " + empleado.getApellidos(), determinarRol(empleado));
    }
    
    public static TipoUsuario determinarRol(Empleado empleado) {
        if (empleado instanceof Enfermeria) {
            return TipoUsuario.ENFERMERIA;
        } else if (empleado instanceof Cirujano) {
            return TipoUsuario.CIRUJANO;
        }
        return TipoUsuario.SECRETARIADO;
    }

    public static void logout() {
        sesion = null;
    }

    public static boolean isSecretariado() {
        return sesion != null && (sesion.getRol() == TipoUsuario.SECRETARIADO || sesion.getRol() == TipoUsuario.ADMIN);
    }

    public static boolean isEnfermeria() {
        return sesion != null && (sesion.getRol() == TipoUsuario.ENFERMERIA || sesion.getRol() == TipoUsuario.ADMIN);
    }

    // De momento sin admin. Admin no es empleado, no debería ver su ficha
    // Cuando metan CU que también haga admin --> puedeHacerX() = isCirujano || isAdmin
    public static boolean isCirujano() { 
        return sesion != null && sesion.getRol() == TipoUsuario.CIRUJANO; 
    }
    
    // Sin uso ahora
    public static boolean isAdmin() { 
        return sesion != null && sesion.getRol() == TipoUsuario.ADMIN; 
    }

    public static boolean existeUsuario(String username) throws IOException, SQLException {
        if (username.equals(cargarPropiedades().getProperty("admin.usuario"))) {
            return true;
        }
        return empleadoDAO.existeUsuario(username);
    }

    static Properties cargarPropiedades() throws IOException {
        Properties propiedades = new Properties();
        try (FileInputStream is = new FileInputStream(RUTA_PROPIEDADES)) {
            propiedades.load(is);
        }
        return propiedades;
    }

    public static SesionUsuario getSesion() {
        return sesion;
    }

    public static boolean haySesion() {
        return sesion != null;
    }

    // Cierra la única conexión con la BD al salir del programa
    public static void cerrarConexion() {
        ConexionBD.cerrarConexion();
    }
}
