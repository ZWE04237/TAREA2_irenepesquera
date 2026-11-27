package com.mycompany.servicios;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;

/**
 *
 * @author irene
 */
public class Validador { //Valida solo los datos introducidos por el usuario

    private static final String LETRAS_NIF = "TRWAGMYFPDXBNJZSQVHLCKE";
    private static final String REGEX_NIF = "^\\d{8}[A-Z]$";
    private static final String REGEX_NIE = "^[XYZ]\\d{7}[A-Z]$";
    private static final String REGEX_TELEFONO = "^(\\+34)?[6789]\\d{8}$"; //Español
    public static final DateTimeFormatter FORMATO_FECHA = DateTimeFormatter.ofPattern("dd/MM/uuuu");
    private static final String EMAIL_REGEX = "^[a-zA-Z0-9._%+-]+@[a-zA-Z0-9.-]+\\.[a-zA-Z]{2,}$";

    public static boolean validarEmail(String email) {
        if (email == null) {
            return false;
        }
        return email.matches(EMAIL_REGEX);
    }

    public static boolean validarNifNie(String doc) {
        if (doc == null) {
            return false;
        }
        doc = doc.toUpperCase().trim();

        if (doc.matches(REGEX_NIF)) {
            return letraNif(doc.substring(0, 8)) == doc.charAt(8);
        } else if (doc.matches(REGEX_NIE)) {
            String nie;

            if (doc.substring(0, 1).equals("X")) {
                nie = "0";
            } else if (doc.substring(0, 1).equals("Y")) {
                nie = "1";
            } else {
                nie = "2";
            }
            return letraNif(nie + doc.substring(1, 8)) == doc.charAt(8);
        }
        return false;
    }

    private static char letraNif(String numero) {
        return LETRAS_NIF.charAt(Integer.parseInt(numero) % 23);
    }
    
    public static boolean esTextoValido(String texto) {
        return texto != null && !texto.isBlank();
    }

    public static boolean esCredencialValida(String credencial) {
        return esTextoValido(credencial) && !credencial.contains(" ");
    }

    public static boolean esTelefonoValido(String telefono) {
        return telefono != null && telefono.trim().matches(REGEX_TELEFONO);
    }

    public static boolean esCategoriaValida(String categoria) {
        return categoria != null && categoria.toUpperCase().matches("[ABC]");
    }

    // Debe existir, no ser futura ni anterior a 1900
    public static LocalDate esFechaValida(String texto) {
        try {
            LocalDate fecha = LocalDate.parse(texto.trim(), FORMATO_FECHA);
            if (fecha.isAfter(LocalDate.now()) || fecha.getYear() < 1900) {
                return null;
            }
            return fecha;
        } catch (DateTimeParseException | NullPointerException e) {
            return null;
        }
    }

    
}
