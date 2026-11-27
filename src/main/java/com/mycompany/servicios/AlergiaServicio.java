/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.mycompany.servicios;

import com.mycompany.modelo.Alergia;
import com.mycompany.modelo.Medicamento;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

/**
 *
 * @author irene
 */

public class AlergiaServicio {

    static String RUTA_ALERGIAS = "src\\main\\alergias";

    private static File[] listarFicheros() {
        File carpeta = new File(RUTA_ALERGIAS);
        // Aunque va a existir...
        if (!carpeta.exists()) {
            carpeta.mkdirs();
        }
        File[] ficheros = carpeta.listFiles((dir, nombre) -> nombre.endsWith(".dat"));
        return ficheros == null ? new File[0] : ficheros;
    }

    // "errores" es la lista de ficheros que no se pueden leer
    public static List<Alergia> listarAlergias(List<String> errores) {
        List<Alergia> alergias = new ArrayList<>();
        for (File f : listarFicheros()) {
            try {
                alergias.add(leerFichero(f));
            } catch (IOException | ClassNotFoundException e) {
                errores.add(f.getName());
            }
        }
        alergias.sort(Comparator.comparing(Alergia::getId));
        return alergias;
    }
    
    private static Alergia leerFichero(File fichero) throws IOException, ClassNotFoundException {
        try (ObjectInputStream ois = new ObjectInputStream(new FileInputStream(fichero))) {
            return (Alergia) ois.readObject();
        }
    }
    
    private static Long calcularSiguienteId() {
        Long maxId = 0L;
        for (File fichero : listarFicheros()) {
            try {
                Alergia a = leerFichero(fichero);
                if (a.getId() > maxId) {
                    maxId = a.getId();
                }
            } catch (IOException | ClassNotFoundException e) {
                System.out.println("Error de lectura");
            }
        }
        return maxId + 1;
    }

    public static Alergia crearAlergia(String nombreAlergia, String nombreMedicamento, String principioActivo, int dosisMaxima) {
        Long id = calcularSiguienteId();
        Medicamento medicamento = new Medicamento(id, nombreMedicamento, principioActivo, dosisMaxima);
        return new Alergia(id, nombreAlergia, medicamento);
    }

    public static Alergia buscarPorId(Long id) throws IOException, ClassNotFoundException {
        File fichero = new File(RUTA_ALERGIAS, id + ".dat");
        if (!fichero.exists()) {
            return null;
        }
        return leerFichero(fichero);
    }

    // Puede sobreescribir
    public static void guardarAlergia(Alergia alergia) throws IOException {
        File fichero = new File(RUTA_ALERGIAS, alergia.getId() + ".dat");
        try (ObjectOutputStream oos = new ObjectOutputStream(new FileOutputStream(fichero))) {
            oos.writeObject(alergia);
        }
    }

    

    
}
