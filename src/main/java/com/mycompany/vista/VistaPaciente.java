/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.mycompany.vista;

import com.mycompany.modelo.Alergia;
import com.mycompany.modelo.Historial;
import com.mycompany.modelo.Paciente;
import com.mycompany.servicios.AlergiaServicio;
import com.mycompany.servicios.PacienteServicio;
import com.mycompany.servicios.Validador;
import java.sql.SQLException;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

/**
 *
 * @author irene
 */
public class VistaPaciente {

    public static void menuGestionPacientes() {
        int input;
        do {
            System.out.println("== GESTIÓN DE PACIENTES ==");
            System.out.println("1. Nuevo paciente");
            System.out.println("2. Modificar paciente");
            System.out.println("3. Buscar pacientes");
            System.out.println("0. Volver");
            input = Consola.seleccionarOpcion();
            switch (input) {
                case 0 -> {
                }
                case 1 -> {
                    nuevoPaciente();
                }
                case 2 -> {
                    modificarPaciente();
                }
                case 3 -> {
                    buscarPacientes();
                }
                default -> {
                    System.out.println("Introduzca un número válido");
                }
            }
        } while (input != 0);
    }

    public static void nuevoPaciente() {
        try {
            String nifnie;
            while (true) {
                nifnie = pedirNifnie(null);
                if (!PacienteServicio.existeNifnie(nifnie, null)) {
                    break;
                }
                System.out.println("Ya existe un paciente con ese NIF/NIE");
            }
            String nombre = Consola.pedirObligatorio("Nombre completo:");
            LocalDate fechaNac = Consola.pedirFechaNac(null);
            String telefono = pedirTelefono(null);
            String email = pedirEmail(null);
            String direccion = Consola.pedirObligatorio("Dirección:");

            System.out.println("== HISTORIAL ==");
            String descripcion = Consola.pedirObligatorio("Descripción del historial:");
            List<Alergia> alergias = seleccionarAlergias(new ArrayList<>());

            Paciente paciente = new Paciente(null, nombre, fechaNac, telefono, email, direccion, nifnie);
            Historial historial = new Historial(null, descripcion);
            historial.setAlergias(new ArrayList<>(alergias));
            paciente.setHistorial(historial);

            System.out.println("== DATOS DEL NUEVO PACIENTE ==");
            mostrarPaciente(paciente);
            if (!Consola.confirmar("¿Desea registrar este paciente?")) {
                System.out.println("Se ha cancelado el registro. No se ha guardado ningún dato.");
                return;
            }
            PacienteServicio.crear(paciente, descripcion, alergias);
            System.out.println("Paciente registrado correctamente con id " + paciente.getId() + " y número de historial " + paciente.getIdHistorial());
        } catch (SQLException e) {
            System.out.println("Error de acceso a la base de datos: " + e.getMessage());
        }
    }

    public static void modificarPaciente() {
        try {
            String nifBuscado = pedirNifnie(null);
            List<Long> noEncontradas = new ArrayList<>();
            Paciente paciente = PacienteServicio.buscarPorNifnie(nifBuscado, noEncontradas);
            if (paciente == null) {
                System.out.println("No existe ningún paciente con NIF/NIE " + nifBuscado);
                return;
            }
            mostrarAlergiasNoEncontradas(noEncontradas);
            System.out.println("== DATOS ACTUALES ==");
            mostrarPaciente(paciente);
            System.out.println("Pulse Enter para mantener el valor actual");

            String nifnie;
            while (true) {
                nifnie = pedirNifnie(paciente.getNifnie());
                if (!PacienteServicio.existeNifnie(nifnie, paciente.getId())) {
                    break;
                }
                System.out.println("Ya existe otro paciente con ese NIF/NIE");
            }
            String nombre = Consola.pedirOpcional("Nombre completo:", paciente.getNombre());
            LocalDate fechaNac = Consola.pedirFechaNac(paciente.getFechaNac());
            String telefono = pedirTelefono(paciente.getTelefono());
            String email = pedirEmail(paciente.getEmail());
            String direccion = Consola.pedirOpcional("Dirección:", paciente.getDireccion());

            Historial historial = paciente.getHistorial();
            if (historial == null) {
                System.out.println("El paciente no tiene historial. No se puede modificar");
                return;
            }
            String descripcion = Consola.pedirOpcional("Descripción del historial:", historial.getDescripcion());
            List<Alergia> alergias = historial.getAlergias();
            if (Consola.confirmar("¿Desea cambiar las alergias del paciente?")) {
                alergias = seleccionarAlergias(alergias);
            }

            if (!Consola.confirmar("¿Desea guardar los cambios?")) {
                System.out.println("Se ha cancelado el registro. No se ha guardado ningún dato.");
                return;
            }
            paciente.setNifnie(nifnie);
            paciente.setNombre(nombre);
            paciente.setFechaNac(fechaNac);
            paciente.setTelefono(telefono);
            paciente.setEmail(email);
            paciente.setDireccion(direccion);
            historial.setDescripcion(descripcion);
            historial.setAlergias(new ArrayList<>(alergias));
            PacienteServicio.modificar(paciente);
            System.out.println("Paciente modificado correctamente.");
        } catch (SQLException e) {
            System.out.println("Error de acceso a la base de datos: " + e.getMessage());
        }
    }

    private static void mostrarAlergiasNoEncontradas(List<Long> ids) {
        if (!ids.isEmpty()) {
            System.out.println("Aviso: no se encuentran los ficheros de las alergias con id " + ids);
        }
    }

    public static void buscarPacientes() {
        System.out.println("== BUSCAR DE PACIENTES ==");
        System.out.println("Rellene los campos por los que quiera filtrar (Enter para pasar)");
        String nombre = Consola.leerLinea("Nombre:");
        String telefono = Consola.leerLinea("Teléfono:");
        String email = Consola.leerLinea("Email:");
        String nifnie = Consola.leerLinea("NIF/NIE:").toUpperCase();
        try {
            List<Long> noEncontradas = new ArrayList<>();
            List<Paciente> pacientes = PacienteServicio.buscar(nombre, telefono, email, nifnie, noEncontradas);
            mostrarAlergiasNoEncontradas(noEncontradas);
            if (pacientes.isEmpty()) {
                System.out.println("No se han encontrado pacientes");
                return;
            }
            System.out.println("Pacientes encontrados: " + pacientes.size());
            for (Paciente p : pacientes) {
                mostrarPaciente(p);
            }
        } catch (SQLException e) {
            System.out.println("Error de acceso a la BD: " + e.getMessage());
        }
    }

    private static String pedirNifnie(String valorActual) {
        while (true) {
            String nifnie = (valorActual == null ? Consola.leerLinea("NIF/NIE:") : Consola.pedirOpcional("NIF/NIE:", valorActual)).toUpperCase();
            if (Validador.validarNifNie(nifnie)) {
                return nifnie;
            }
            System.out.println("El documento es incorrecto");
        }
    }

    private static String pedirTelefono(String valorActual) {
        while (true) {
            String telefono = valorActual == null ? Consola.leerLinea("Teléfono:") : Consola.pedirOpcional("Teléfono:", valorActual);
            if (Validador.esTelefonoValido(telefono)) {
                return telefono;
            }
            System.out.println("El teléfono es incorrecto. Compruebe que tenga 9 dígitos");
        }
    }

    private static String pedirEmail(String valorActual) {
        while (true) {
            String email = valorActual == null
                    ? Consola.leerLinea("Email:")
                    : Consola.pedirOpcional("Email:", valorActual);
            if (Validador.validarEmail(email)) {
                return email;
            }
            System.out.println("El email es incorrecto");
        }
    }

    private static List<Alergia> seleccionarAlergias(List<Alergia> actuales) {
        List<Alergia> disponibles = AlergiaServicio.listarAlergias(new ArrayList<>());
        if (disponibles.isEmpty()) {
            System.out.println("No hay alergias registradas");
            return new ArrayList<>();
        }
        System.out.println("== ALERGIAS REGISTRADAS ==");
        for (Alergia a : disponibles) {
            System.out.println(a.getId() + ". " + a.getNombre() + " (" + a.getMedicamento().getNombre() + ")");
        }
        if (!actuales.isEmpty()) {
            System.out.println("Alergias del paciente: " + idsTexto(actuales));
        }
        while (true) {
            String texto = Consola.leerLinea("IDs de las alergias del paciente (Enter si no tiene ninguna):");
            List<Alergia> elegidas = new ArrayList<>();
            if (texto.isEmpty()) {
                return elegidas;
            }
            boolean correcto = true;
            for (String trozo : texto.split(",")) {
                Alergia alergia = null;
                try {
                    Long id = Long.parseLong(trozo.trim());
                    for (Alergia a : disponibles) {
                        if (a.getId().equals(id)) {
                            alergia = a;
                        }
                    }
                } catch (NumberFormatException e) {
                    if (alergia == null) {
                        System.out.println("No existe la alergia '" + trozo.trim() + "'");
                        correcto = false;
                    } else if (!elegidas.contains(alergia)) {
                        elegidas.add(alergia);
                    }
                }
                if (correcto) {
                    return elegidas;
                }
            }
        }
    }

    public static void mostrarPaciente(Paciente p) {
        System.out.println("== PACIENTE ==");
        System.out.println("Paciente " + (p.getId() == null ? "(nuevo)" : "nº " + p.getId()));
        System.out.println("Nombre: " + p.getNombre());
        System.out.println("NIF/NIE: " + p.getNifnie());
        System.out.println("Fecha nacimiento: " + p.getFechaNac().format(Validador.FORMATO_FECHA));
        System.out.println("Teléfono: " + p.getTelefono());
        System.out.println("Email: " + p.getEmail());
        System.out.println("Dirección: " + p.getDireccion());
        Historial h = p.getHistorial();
        if (h == null) {
            System.out.println("(sin historial)");
            return;
        }
        System.out.println("Historial " + (h.getNumHistorial() == null ? "(nuevo)" : "nº " + h.getNumHistorial()));
        System.out.println("Descripción: " + h.getDescripcion());
        if (h.getAlergias().isEmpty()) {
            System.out.println("Alergias: Ninguna");
        } else {
            System.out.println("Alergias:");
            for (Alergia a : h.getAlergias()) {
                System.out.println("      - " + a.getNombre() + " (medicamento: " + a.getMedicamento().getNombre()
                        + ", principio activo: " + a.getMedicamento().getPrincipioActivo()
                        + ", dosis máx.: " + a.getMedicamento().getDosisMax() + " mg)");
            }
        }
    }

    private static String idsTexto(List<Alergia> alergias) {
        List<Long> ids = new ArrayList<>();
        for (Alergia a : alergias) {
            ids.add(a.getId());
        }
        return ids.toString();
    }
}
