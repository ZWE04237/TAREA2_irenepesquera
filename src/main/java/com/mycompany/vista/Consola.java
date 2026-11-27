/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.mycompany.vista;

import com.mycompany.servicios.Validador;
import java.time.LocalDate;
import java.util.Scanner;

/**
 *
 * @author irene
 */

// Al hacer pruebas tener varios Scanner me daba problemas, así que concentré en esta clase todo lo relativo a inputs de usuario
// Por ende, este será el único Scanner de todo el programa

public class Consola {
    private static final Scanner sc = new Scanner(System.in);

    // Métodos siguientes no aceptan void
    public static String leerLinea(String mensaje) {
        System.out.println(mensaje);
        return sc.nextLine().trim();
    }

    public static int seleccionarOpcion() {
        try {
            return Integer.parseInt(leerLinea("Introduzca una opción"));
        } catch (NumberFormatException e) {
            return -1; // --> muestra default
        }
    }

    public static String pedirObligatorio(String mensaje) {
        String texto;
        do {
            texto = leerLinea(mensaje);
            if (!Validador.esTextoValido(texto)) {
                System.out.println("El campo no puede estar vacío");
            }
        } while (!Validador.esTextoValido(texto));
        return texto;
    }

    // Enter no modifica (edición)
    public static String pedirOpcional(String mensaje, String valorActual) {
        String texto = leerLinea(mensaje + valorActual);
        return texto.isEmpty() ? valorActual : texto;
    }

    public static int pedirNum(String mensaje, int min, int max) {
        while (true) {
            try {
                int numero = Integer.parseInt(leerLinea(mensaje));
                if (numero >= min && numero <= max) {
                    return numero;
                }
                System.out.println(enRango(min, max));
            } catch (NumberFormatException e) {
                System.out.println("Introduzca un número válido");
            }
        }
    }

    // Igual pero Enter mantiene valor actual
    public static int pedirNumEdicion(String mensaje, int valorActual, int min, int max) {
        while (true) {
            String input = leerLinea(mensaje + " [" + valorActual + "]");
            if (input.isEmpty()) {
                return valorActual;
            }
            try {
                int numero = Integer.parseInt(input);
                if (numero >= min && numero <= max) {
                    return numero;
                }
                System.out.println(enRango(min, max));
            } catch (NumberFormatException e) {
                System.out.println("Introduzca un número válido");
            }
        }
    }

    private static String enRango(int min, int max) {
        if (max == Integer.MAX_VALUE) {
            return "Introduzca un número mayor o igual que " + min;
        }
        return "Introduzca un número entre " + min + " y " + max;
    }

    public static boolean confirmar(String mensaje) {
        return leerLinea(mensaje + " (S/N):").equalsIgnoreCase("S");
    }

    // Enter la mantiene
    public static LocalDate pedirFechaNac(LocalDate valorActual) {
        while (true) {
            String texto = valorActual == null ? Consola.leerLinea("Fecha de nacimiento (dd/mm/aaaa):") : Consola.pedirOpcional("Fecha de nacimiento (dd/mm/aaaa):", valorActual.format(Validador.FORMATO_FECHA));
            LocalDate fecha = Validador.esFechaValida(texto);
            if (fecha != null) {
                return fecha;
            }
            System.out.println("Fecha incorrecta. Compruebe que exista y cumpla con el formato dd/mm/aaaa,");
        }
    }
}
