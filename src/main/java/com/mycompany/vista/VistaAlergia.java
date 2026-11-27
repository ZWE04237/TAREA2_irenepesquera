/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.mycompany.vista;

import com.mycompany.modelo.Alergia;
import com.mycompany.modelo.Medicamento;
import com.mycompany.servicios.AlergiaServicio;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

/**
 *
 * @author irene
 */
public class VistaAlergia {

    public static void menuGestionAlergias() {
        int input;
        do {
            System.out.println("== GESTIÓN DE ALERGIAS ==");
            System.out.println("1. Ver alergias");
            System.out.println("2. Registrar alergia");
            System.out.println("3. Editar alergia");
            System.out.println("0. Volver");
            input = Consola.seleccionarOpcion();
            switch (input) {
                case 0 -> {
                }
                case 1 -> {
                    verAlergias();
                }
                case 2 -> {
                    nuevaAlergia();
                }
                case 3 -> {
                    editarAlergia();
                }
                default -> {
                    System.out.println("Introduzca un número válido");
                }
            }
        } while (input != 0);
    }

    public static void verAlergias() {
        List<String> errores = new ArrayList<>();
        List<Alergia> alergias = AlergiaServicio.listarAlergias(errores);
        for (String fichero : errores) {
            System.out.println("Error de lectura del fichero " + fichero);
        }
        if (alergias.isEmpty()) {
            System.out.println("Aún no existen alergias registradas");
            return;
        }
        System.out.println("== LISTADO DE ALERGIAS ==");
        for (Alergia a : alergias) {
            System.out.println(a);
        }
    }

    public static void nuevaAlergia() {
        String nombreAlergia = Consola.pedirObligatorio("Nombre de la alergia:");
        String nombreMedicamento = Consola.pedirObligatorio("Nombre del medicamento:");
        String principioActivo = Consola.pedirObligatorio("Principio activo:");
        int dosisMaxima = Consola.pedirNum("Dosis máxima (mg):", 1, Integer.MAX_VALUE);

        Alergia alergia = AlergiaServicio.crearAlergia(nombreAlergia, nombreMedicamento, principioActivo, dosisMaxima);
        System.out.println("== NUEVA ALERGIA ==");
        System.out.println(alergia);
        if (!Consola.confirmar("¿Desea guardar la alergia?")) {
            System.out.println("Se ha cancelado el registro. No se ha guardado ningún dato.");
            return;
        }
        try {
            AlergiaServicio.guardarAlergia(alergia);
            System.out.println("Alergia creada correctamente");
        } catch (IOException e) {
            System.out.println("Error de escritura");
        }
    }

    public static void editarAlergia() {
        Long id;
        try {
            id = Long.valueOf(Consola.leerLinea("Introduzca el ID de la alergia a editar:"));
        } catch (NumberFormatException e) {
            System.out.println("Dato inválido");
            return;
        }
        try {
            Alergia alergia = AlergiaServicio.buscarPorId(id);
            if (alergia == null) {
                System.out.println("No existe ninguna alergia con id " + id);
                return;
            }
            Medicamento medicamento = alergia.getMedicamento();

            System.out.println("== DATOS ACTUALES ==");
            System.out.println(alergia);
            System.out.println("Pulse Enter para mantener el valor actual");
            String nombreAlergia = Consola.pedirOpcional("Nombre de la alergia:", alergia.getNombre());
            String nombreMedicamento = Consola.pedirOpcional("Nombre del medicamento:", medicamento.getNombre());
            String principioActivo = Consola.pedirOpcional("Principio activo:", medicamento.getPrincipioActivo());
            int dosisMax = Consola.pedirNumEdicion("Dosis máxima (mg):", medicamento.getDosisMax(), 1, Integer.MAX_VALUE);

            if (!Consola.confirmar("¿Desea guardar los cambios?")) {
                System.out.println("Se ha cancelado el registro. No se ha guardado ningún dato.");
                return;
            }
            alergia.setNombre(nombreAlergia);
            medicamento.setNombre(nombreMedicamento);
            medicamento.setPrincipioActivo(principioActivo);
            medicamento.setDosisMax(dosisMax);
            AlergiaServicio.guardarAlergia(alergia);
            System.out.println("Alergia actualizada correctamente.");
        } catch (IOException | ClassNotFoundException e) {
            System.out.println("Error de lectura/escritura del fichero de la alergia");
        }
    }
}
