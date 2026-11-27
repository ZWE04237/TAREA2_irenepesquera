package com.mycompany.vista;

import com.mycompany.modelo.Cirujano;
import com.mycompany.modelo.Empleado;
import com.mycompany.modelo.Enfermeria;
import com.mycompany.modelo.Especialidades;
import com.mycompany.modelo.Secretariado;
import com.mycompany.servicios.AutenticacionServicio;
import com.mycompany.servicios.EmpleadoServicio;
import com.mycompany.servicios.Validador;
import java.io.IOException;
import java.sql.SQLException;
import java.util.ArrayList;

/**
 *
 * @author irene
 */
public class VistaEmpleado {

    public static void menuEspecialidades() {
        System.out.println("1. Odontología");
        System.out.println("2. Fisioterapia");
        System.out.println("3. Ginecología");
        System.out.println("4. Cirugía plástica");
        System.out.println("5. Digestivo");
        System.out.println("6. Cirugía pediátrica");
        System.out.println("7. Radiología");
        System.out.println("8. Geriatría");
        System.out.println("0. Finalizar");
        System.out.println("Introduzca las especialidades");
    }

    public static void registrarEmpleado() {
        try {
            String username;
            do {
                username = Consola.leerLinea("Nombre de usuario:");
                if (!Validador.esCredencialValida(username)) {
                    System.out.println("El nombre de usuario no puede estar vacío ni contener espacios en blanco");
                    username = null;
                } else if (AutenticacionServicio.existeUsuario(username)) {
                    System.out.println("El nombre de usuario ya existe en el sistema");
                    username = null;
                }
            } while (username == null);

            String contrasenia;
            boolean contraseniaOk;
            do {
                contrasenia = Consola.leerLinea("Contraseña:");
                String contraseniaRepe = Consola.leerLinea("Repetir contraseña:");
                contraseniaOk = true;
                if (!Validador.esCredencialValida(contrasenia)) {
                    System.out.println("La contraseña no puede estar vacía ni contener espacios en blanco");
                    contraseniaOk = false;
                } else if (!contrasenia.equals(contraseniaRepe)) {
                    System.out.println("Las contraseñas no coinciden");
                    contraseniaOk = false;
                }
            } while (!contraseniaOk);

            // Datos personales
            String nombre = Consola.pedirObligatorio("Nombre:");
            String apellidos = Consola.pedirObligatorio("Apellidos:");

            String telefono;
            do {
                telefono = Consola.leerLinea("Teléfono:");
                if (!Validador.esTelefonoValido(telefono)) {
                    System.out.println("Teléfono inválido. Compruebe que tenga 9 dígitos");
                }
            } while (!Validador.esTelefonoValido(telefono));

            String email;
            do {
                email = Consola.leerLinea("Email:");
                if (!Validador.validarEmail(email)) {
                    System.out.println("El email es incorrecto");
                    email = null;
                }
            } while (email == null);

            String nifnie;
            do {
                nifnie = Consola.leerLinea("NIF/NIE:").toUpperCase();
                if (!Validador.validarNifNie(nifnie)) {
                    System.out.println("El NIF/NIE es incorrecto");
                    nifnie = null;
                } else if (EmpleadoServicio.existeNifnie(nifnie)) {
                    System.out.println("Ya existe un empleado con ese NIF/NIE");
                    nifnie = null;
                }
            } while (nifnie == null);

            String direccion = Consola.pedirObligatorio("Dirección:");

            // Datos exclusivos del rol
            System.out.println("Seleccione el rol:");
            System.out.println("1. ENFERMERÍA");
            System.out.println("2. SECRETARIADO");
            System.out.println("3. CIRUJANO");
            int input = Consola.pedirNum("Rol (1-3):", 1, 3);

            Empleado empleado;
            switch (input) {
                case 1 -> {
                    String categoria;
                    do {
                        categoria = Consola.leerLinea("Introduzca la categoría (A/B/C)").toUpperCase();
                        if (!Validador.esCategoriaValida(categoria)) {
                            System.out.println("Categoría inválida. Escoja A, B o C");
                        }
                    } while (!Validador.esCategoriaValida(categoria));
                    empleado = new Enfermeria(categoria.charAt(0), nombre, apellidos, telefono, email, nifnie, direccion);
                }
                case 2 -> {
                    int aniosExperiencia = Consola.pedirNum("Años de experiencia:", 0, 50);
                    empleado = new Secretariado(aniosExperiencia, nombre, apellidos, telefono, email, nifnie, direccion);
                }
                default -> {
                    ArrayList<Especialidades> especialidades = new ArrayList<>();
                    int inputCir;
                    do {
                        menuEspecialidades();
                        inputCir = Consola.pedirNum("Especialidad (0 para finalizar):", 0, 8);
                        if (inputCir != 0) {
                            Especialidades especialidad = Especialidades.values()[inputCir - 1];
                            if (especialidades.contains(especialidad)) {
                                System.out.println("Esa especialidad ya está añadida");
                            } else {
                                especialidades.add(especialidad);
                                System.out.println("Añadida: " + especialidad);
                            }
                        } else if (especialidades.isEmpty()) {
                            System.out.println("Debe seleccionar al menos una especialidad");
                        }
                    } while (inputCir != 0 || especialidades.isEmpty());
                    empleado = new Cirujano(especialidades, nombre, apellidos, telefono, email, nifnie, direccion);
                }
            }
            empleado.setUsuario(username);
            empleado.setPassword(contrasenia);

            // Confirmación antes de guardar
            System.out.println("== DATOS DEL NUEVO EMPLEADO ==");
            System.out.println(empleado);
            if (!Consola.confirmar("¿Desea registrar este empleado?")) {
                System.out.println("Se ha cancelado el registro. No se ha guardado ningún dato.");
                return;
            }
            EmpleadoServicio.registrar(empleado);
            System.out.println("Empleado registrado correctamente");
        } catch (IOException e) {
            System.out.println("Error de lectura");
        } catch (SQLException e) {
            System.out.println("Error de acceso a la base de datos: " + e.getMessage());
        }
    }

    public static void verFicha() {
        try {
            Empleado empleado = EmpleadoServicio.verFicha(AutenticacionServicio.getSesion().getUsername());
            if (!(empleado instanceof Cirujano cirujano)) {
                System.out.println("No se encuentra su ficha de cirujano/a");
                return;
            }
            System.out.println("== MI FICHA ==");
            System.out.println("Datos personales");
            System.out.println("Nombre: " + cirujano.getNombre() + " " + cirujano.getApellidos());
            System.out.println("NIF/NIE: " + cirujano.getNifnie());
            System.out.println("Teléfono: " + cirujano.getTelefono());
            System.out.println("Email: " + cirujano.getEmail());
            System.out.println("Dirección: " + cirujano.getDireccion());
            System.out.println("Datos profesionales");
            System.out.println("Especialidades:");
            String[] nombres = {"Odontología", "Fisioterapia", "Ginecología", "Cirugía plástica",
                "Digestivo", "Cirugía pediátrica", "Radiología", "Geriatría"};
            for (Especialidades esp : cirujano.getEspecialidades()) {
                System.out.println("    - " + nombres[esp.ordinal()]);
            }
        } catch (SQLException e) {
            System.out.println("Error de acceso a la base de datos: " + e.getMessage());
        }
    }
}
