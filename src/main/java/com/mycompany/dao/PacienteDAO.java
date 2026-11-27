/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.mycompany.dao;

import com.mycompany.modelo.Historial;
import com.mycompany.modelo.Paciente;
import java.sql.Connection;
import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;

/**
 *
 * @author irene
 */
public class PacienteDAO {

    public void insertar(Paciente paciente, Historial historial, List<Long> idsAlergias) throws SQLException {
        Connection con = ConexionBD.getConexion();
        HistorialDAO historialDAO = new HistorialDAO();
        try {
            con.setAutoCommit(false);
            String sql = "insert into paciente (nombre, fecha_nac, telefono, email, direccion, nifnie) values (?, ?, ?, ?, ?, ?)";
            try (PreparedStatement ps = con.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
                rellenarDatos(ps, paciente);
                ps.executeUpdate();
                try (ResultSet rs = ps.getGeneratedKeys()) {
                    rs.next();
                    paciente.setId(rs.getLong(1));
                }
            }
            historial.setIdPaciente(paciente.getId());
            historialDAO.insertar(historial);
            for (Long idAlergia : idsAlergias) {
                historialDAO.asociarAlergia(historial.getNumHistorial(), idAlergia);
            }
            con.commit();
            paciente.setIdHistorial(historial.getNumHistorial());
            paciente.setHistorial(historial);
        } catch (SQLException e) {
            con.rollback();
            throw e;
        } finally {
            con.setAutoCommit(true);
        }
    }

    public void actualizar(Paciente paciente, Historial historial, List<Long> idsAlergias) throws SQLException {
        Connection con = ConexionBD.getConexion();
        HistorialDAO historialDAO = new HistorialDAO();
        con.setAutoCommit(false);
        try {
            String sql = "update paciente set nombre = ?, fecha_nac = ?, telefono = ?, email = ?, direccion = ?, nifnie = ? where id = ?";
            try (PreparedStatement ps = con.prepareStatement(sql)) {
                rellenarDatos(ps, paciente);
                ps.setLong(7, paciente.getId());
                ps.executeUpdate();
            }
            historialDAO.actualizarDescripcion(historial);
            historialDAO.eliminarAlergias(historial.getNumHistorial());
            for (Long idAlergia : idsAlergias) {
                historialDAO.asociarAlergia(historial.getNumHistorial(), idAlergia);
            }
            con.commit();
        } catch (SQLException e) {
            con.rollback();
            throw e;
        } finally {
            con.setAutoCommit(true);
        }
    }
    
    private void rellenarDatos(PreparedStatement ps, Paciente paciente) throws SQLException {
        ps.setString(1, paciente.getNombre());
        ps.setDate(2, Date.valueOf(paciente.getFechaNac()));
        ps.setString(3, paciente.getTelefono());
        ps.setString(4, paciente.getEmail());
        ps.setString(5, paciente.getDireccion());
        ps.setString(6, paciente.getNifnie());
    }
    

    public Paciente buscarPorId(Long id) throws SQLException {
        String sql = "select * from paciente where id = ?";
        try (PreparedStatement ps = ConexionBD.getConexion().prepareStatement(sql)) {
            ps.setLong(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? leerPaciente(rs) : null;
            }
        }
    }

    public Paciente buscarPorNifnie(String nifnie) throws SQLException {
        String sql = "select * from paciente where nifnie = ?";
        try (PreparedStatement ps = ConexionBD.getConexion().prepareStatement(sql)) {
            ps.setString(1, nifnie);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? leerPaciente(rs) : null;
            }
        }
    }

    // No está en Validador porque rompería MVC --> consulta base de datos
    // Validador es para aquello que no accede a nada externo (formatos, etc.)
    public boolean existeNifnie(String nifnie, Long idExcluir) throws SQLException {
        String sql = "select 1 from paciente where nifnie = ? and id <> ?";
        try (PreparedStatement ps = ConexionBD.getConexion().prepareStatement(sql)) {
            ps.setString(1, nifnie);
            ps.setLong(2, idExcluir == null ? -1L : idExcluir);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next();
            }
        }
    }

    public ArrayList<Paciente> buscar(String nombre, String telefono, String email, String nifnie) throws SQLException {
        StringBuilder sql = new StringBuilder("select * from paciente where 1 = 1");
        ArrayList<String> valores = new ArrayList<>();
        if (nombre != null && !nombre.isBlank()) {
            sql.append(" and nombre = ?");
            valores.add(nombre.trim());
        }
        if (telefono != null && !telefono.isBlank()) {
            sql.append(" and telefono = ?");
            valores.add(telefono.trim());
        }
        if (email != null && !email.isBlank()) {
            sql.append(" and email = ?");
            valores.add(email.trim());
        }
        if (nifnie != null && !nifnie.isBlank()) {
            sql.append(" and nifnie = ?");
            valores.add(nifnie.trim().toUpperCase());
        }
        sql.append(" order by nombre");

        ArrayList<Paciente> pacientes = new ArrayList<>();
        try (PreparedStatement ps = ConexionBD.getConexion().prepareStatement(sql.toString())) {
            for (int i = 0; i < valores.size(); i++) {
                ps.setString(i + 1, valores.get(i));
            }
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    pacientes.add(leerPaciente(rs));
                }
            }
        }
        return pacientes;
    }

    private Paciente leerPaciente(ResultSet rs) throws SQLException {
        return new Paciente(rs.getLong("id"), rs.getString("nombre"), rs.getDate("fecha_nac").toLocalDate(),
                rs.getString("telefono"), rs.getString("email"), rs.getString("direccion"), rs.getString("nifnie"));
    }
}
