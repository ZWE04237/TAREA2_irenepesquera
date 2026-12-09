package com.mycompany.vista;

/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
import com.mycompany.modelo.SesionUsuario;
import com.mycompany.servicios.AutenticacionServicio;
import java.io.IOException;
import java.sql.SQLException;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/**
 * 
 * @author PC06
 */
@SpringBootApplication
public class Main {
    static int opcion = -1;

    public static void main(String[] args) {
        do {
            if (!AutenticacionServicio.haySesion()) {
                menuInvitado();
                opcion = Consola.seleccionarOpcion();
                switch (opcion) {
                    case 0 -> {
                        System.out.println("FIN DEL PROGRAMA");
                    }
                    case 1 -> {
                        introducirCredenciales();
                    }
                    default -> {
                        System.out.println("Introduzca un número válido");
                    }
                }
            } else {
                menuUsuario();
                opcion = Consola.seleccionarOpcion();
                switch (opcion) {
                    case 0 -> {
                        System.out.println("FIN DEL PROGRAMA");
                    }
                    case 1 -> {
                        logout();
                    }
                    case 2 -> {
                        if (AutenticacionServicio.isSecretariado()) {
                            VistaEmpleado.registrarEmpleado();
                        } else {
                            System.out.println("Introduzca un número válido");
                        }
                    }
                    case 3 -> {
                        if (AutenticacionServicio.isEnfermeria()) {
                            VistaAlergia.menuGestionAlergias();
                        } else {
                            System.out.println("Introduzca un número válido");
                        }
                    }
                    case 4 -> {
                        if (AutenticacionServicio.isSecretariado()) {
                            VistaPaciente.menuGestionPacientes();
                        } else {
                            System.out.println("Introduzca un número válido");
                        }
                    }
                    case 5 -> {
                        if (AutenticacionServicio.isCirujano()) {
                            VistaEmpleado.verFicha();
                        } else {
                            System.out.println("Introduzca un número válido");
                        }
                    }
                    default -> {
                        System.out.println("Introduzca un número válido");
                    }
                }
            }

        } while (opcion != 0);
        AutenticacionServicio.cerrarConexion();
    }

    // == MENÚS ==
    public static void menuInvitado() {
        System.out.println("== MENÚ ==");
        System.out.println("1. Login");
        System.out.println("0. Salir");
    }

    public static void menuUsuario() {
        SesionUsuario sesion = AutenticacionServicio.getSesion();
        System.out.println("== MENÚ (" + sesion.getRol().name().toLowerCase() + ") ==");
        System.out.println("1. Logout");
        if (AutenticacionServicio.isSecretariado()) {
            System.out.println("2. Registrar empleado");
        }
        if (AutenticacionServicio.isEnfermeria()) {
            System.out.println("3. Gestión alergias");
        }
        if (AutenticacionServicio.isSecretariado()) {
            System.out.println("4. Gestión pacientes");
        }
        if (AutenticacionServicio.isCirujano()) {
            System.out.println("5. Ver mi ficha");
        }
        System.out.println("0. Salir");
    }

    // == AUTENTICACIÓN ==
    public static void introducirCredenciales() {
        String usuario = Consola.leerLinea("Usuario:");
        String contrasenia = Consola.leerLinea("Contraseña:");
        if (usuario.isEmpty() || contrasenia.isEmpty()) {
            System.out.println("Rellene ambos campos");
            return;
        }
        if (usuario.contains(" ") || contrasenia.contains(" ")) {
            System.out.println("El usuario y la contraseña no pueden contener espacios en blanco");
            return;
        }
        try {
            SesionUsuario sesion = AutenticacionServicio.login(usuario, contrasenia);
            if (sesion == null) {
                System.out.println("Usuario o contraseña incorrecta");
            } else {
                System.out.println("Bienvenid@, " + sesion.getNombre());
            }
        } catch (IOException e) {
            System.out.println("Error de lectura");
        } catch (SQLException e) {
            System.out.println("Error en la base de datos");
        }
    }

    public static void logout() {
        System.out.println("Sesión cerrada. Hasta pronto, " + AutenticacionServicio.getSesion().getNombre());
        AutenticacionServicio.logout();
    }

}
