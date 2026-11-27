/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.mycompany.dao;

import com.mycompany.modelo.Historial;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;

/**
 *
 * @author irene
 */
public class HistorialDAO { //Solo se guarda el ID de cada alergia

    public Long insertar(Historial historial) throws SQLException {
        String sql = "insert into historial (descripcion, id_paciente) values (?, ?)";
        try (PreparedStatement ps = ConexionBD.getConexion().prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setString(1, historial.getDescripcion());
            ps.setLong(2, historial.getIdPaciente());
            ps.executeUpdate();
            try (ResultSet rs = ps.getGeneratedKeys()) {
                rs.next();
                historial.setNumHistorial(rs.getLong(1));
            }
        }
        return historial.getNumHistorial();
    }

    public boolean actualizarDescripcion(Historial historial) throws SQLException {
        String sql = "update historial set descripcion = ? where num_historial = ?";
        try (PreparedStatement ps = ConexionBD.getConexion().prepareStatement(sql)) {
            ps.setString(1, historial.getDescripcion());
            ps.setLong(2, historial.getNumHistorial());
            return ps.executeUpdate() == 1;
        }
    }

    public Historial buscarPorPaciente(Long idPaciente) throws SQLException {
        String sql = "select * from historial where id_paciente = ?";
        try (PreparedStatement ps = ConexionBD.getConexion().prepareStatement(sql)) {
            ps.setLong(1, idPaciente);
            try (ResultSet rs = ps.executeQuery()) {
                if (!rs.next()) {
                    return null;
                }
                Historial historial = new Historial(rs.getLong("num_historial"), rs.getString("descripcion"));
                historial.setIdPaciente(rs.getLong("id_paciente"));
                return historial;
            }
        }
    }

    public void asociarAlergia(Long numHistorial, Long idAlergia) throws SQLException {
        String sql = "insert into historial_alergia (id_historial, id_alergia) values (?, ?)";
        try (PreparedStatement ps = ConexionBD.getConexion().prepareStatement(sql)) {
            ps.setLong(1, numHistorial);
            ps.setLong(2, idAlergia);
            ps.executeUpdate();
        }
    }

    public void eliminarAlergia(Long numHistorial, Long idAlergia) throws SQLException {
        String sql = "delete from historial_alergia where id_historial = ? and id_alergia = ?";
        try (PreparedStatement ps = ConexionBD.getConexion().prepareStatement(sql)) {
            ps.setLong(1, numHistorial);
            ps.setLong(2, idAlergia);
            ps.executeUpdate();
        }
    }

    public void eliminarAlergias(Long numHistorial) throws SQLException {
        String sql = "delete from historial_alergia where id_historial = ?";
        try (PreparedStatement ps = ConexionBD.getConexion().prepareStatement(sql)) {
            ps.setLong(1, numHistorial);
            ps.executeUpdate();
        }
    }

    public ArrayList<Long> buscarIdsAlergias(Long numHistorial) throws SQLException {
        ArrayList<Long> ids = new ArrayList<>();
        String sql = "select id_alergia from historial_alergia where id_historial = ? order by id_alergia";
        try (PreparedStatement ps = ConexionBD.getConexion().prepareStatement(sql)) {
            ps.setLong(1, numHistorial);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    ids.add(rs.getLong(1));
                }
            }
        }
        return ids;
    }
}
