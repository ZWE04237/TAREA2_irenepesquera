/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.mycompany.servicios;

import com.mycompany.dao.HistorialDAO;
import com.mycompany.dao.PacienteDAO;
import com.mycompany.modelo.Alergia;
import com.mycompany.modelo.Historial;
import com.mycompany.modelo.Paciente;
import java.io.IOException;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

/**
 *
 * @author irene
 */

public class PacienteServicio {
    private static final PacienteDAO pacienteDAO = new PacienteDAO();
    private static final HistorialDAO historialDAO = new HistorialDAO();

    public static void crear(Paciente paciente, String descripcionHistorial, List<Alergia> alergias) throws SQLException {
        Historial historial = new Historial(null, descripcionHistorial);
        historial.setAlergias(new ArrayList<>(alergias));
        pacienteDAO.insertar(paciente, historial, idsDe(alergias));
    }

    public static void modificar(Paciente paciente) throws SQLException {
        Historial historial = paciente.getHistorial();
        pacienteDAO.actualizar(paciente, historial, idsDe(historial.getAlergias()));
    }

    private static List<Long> idsDe(List<Alergia> alergias) {
        List<Long> ids = new ArrayList<>();
        for (Alergia a : alergias) {
            ids.add(a.getId());
        }
        return ids;
    }
    
    // idExcluir es el propio paciente al modificar
    public static boolean existeNifnie(String nifnie, Long idExcluir) throws SQLException {
        return pacienteDAO.existeNifnie(nifnie, idExcluir);
    }

    public static Paciente buscarPorNifnie(String nifnie, List<Long> alergiasNoEncontradas) throws SQLException {
        Paciente paciente = pacienteDAO.buscarPorNifnie(nifnie);
        if (paciente != null) {
            cargarHistorial(paciente, alergiasNoEncontradas);
        }
        return paciente;
    }

    public static List<Paciente> buscar(String nombre, String telefono, String email, String nifnie,
            List<Long> alergiasNoEncontradas) throws SQLException {
        List<Paciente> pacientes = pacienteDAO.buscar(nombre, telefono, email, nifnie);
        for (Paciente p : pacientes) {
            cargarHistorial(p, alergiasNoEncontradas);
        }
        return pacientes;
    }

    private static void cargarHistorial(Paciente paciente, List<Long> alergiasNoExisten) throws SQLException {
        Historial historial = historialDAO.buscarPorPaciente(paciente.getId());
        if (historial == null) {
            return;
        }
        ArrayList<Alergia> alergias = new ArrayList<>();
        for (Long idAlergia : historialDAO.buscarIdsAlergias(historial.getNumHistorial())) {
            try {
                Alergia alergia = AlergiaServicio.buscarPorId(idAlergia);
                if (alergia != null) {
                    alergias.add(alergia);
                } else {
                    alergiasNoExisten.add(idAlergia);
                }
            } catch (IOException | ClassNotFoundException e) {
                alergiasNoExisten.add(idAlergia);
            }
        }
        historial.setAlergias(alergias);
        paciente.setHistorial(historial);
        paciente.setIdHistorial(historial.getNumHistorial());
    }


}
