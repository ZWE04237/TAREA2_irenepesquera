/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.mycompany.dao;

import com.mycompany.modelo.Cirujano;
import com.mycompany.modelo.Empleado;
import com.mycompany.modelo.Enfermeria;
import com.mycompany.modelo.Especialidades;
import com.mycompany.modelo.Secretariado;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;

/**
 *
 * @author irene
 */
public class EmpleadoDAO {

    public void insertar(Empleado empleado) throws SQLException {
        Connection con = ConexionBD.getConexion();
        try {
            con.setAutoCommit(false); // Por si falla
            String sql = "insert into empleado (nombre, apellidos, telefono, email, nifnie, direccion, usuario, password, tipo) "
                    + "values (?, ?, ?, ?, ?, ?, ?, ?, ?)";
            PreparedStatement ps = con.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS);
            ps.setString(1, empleado.getNombre());
            ps.setString(2, empleado.getApellidos());
            ps.setString(3, empleado.getTelefono());
            ps.setString(4, empleado.getEmail());
            ps.setString(5, empleado.getNifnie());
            ps.setString(6, empleado.getDireccion());
            ps.setString(7, empleado.getUsuario());
            ps.setString(8, empleado.getPassword());
            ps.setString(9, tipoDe(empleado));
            ps.executeUpdate();

            ResultSet rs = ps.getGeneratedKeys();
            rs.next();
            Long id = rs.getLong(1);

            // Datos concretos del rol
            if (empleado instanceof Secretariado s) {
                ps = con.prepareStatement("insert into secretariado (id_empleado, anios_experiencia) values (?, ?)");
                ps.setLong(1, id);
                ps.setInt(2, s.getAniosExperiencia());
                ps.executeUpdate();
            } else if (empleado instanceof Enfermeria en) {
                ps = con.prepareStatement("insert into enfermeria (id_empleado, categoria) values (?, ?)");
                ps.setLong(1, id);
                ps.setString(2, String.valueOf(en.getCategoria()));
                ps.executeUpdate();
            } else if (empleado instanceof Cirujano c) {
                ps = con.prepareStatement("insert into cirujano (id_empleado) values (?)");
                ps.setLong(1, id);
                ps.executeUpdate();
                for (Especialidades esp : c.getEspecialidades()) {
                    ps = con.prepareStatement("insert into cirujanoEspecialidad (id_cirujano, id_especialidad) values (?, ?)");
                    ps.setLong(1, id);
                    ps.setInt(2, esp.ordinal() + 1);
                    ps.executeUpdate();
                }
            }

            con.commit();
            empleado.setId(id);
        } catch (SQLException e) {
            con.rollback(); // No se guarda
            throw e;
        } finally {
            con.setAutoCommit(true);
        }
    }
    
    private String tipoDe(Empleado empleado) {
        if (empleado instanceof Secretariado) {
            return "SECRETARIADO";
        } else if (empleado instanceof Enfermeria) {
            return "ENFERMERIA";
        }
        return "CIRUJANO";
    }

    // Deben ser únicos
    public boolean existeUsuario(String usuario) throws SQLException {
        String sql = "select 1 from empleado where usuario = ?";
        try (PreparedStatement ps = ConexionBD.getConexion().prepareStatement(sql)) {
            ps.setString(1, usuario);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next();
            }
        }
    }

    public boolean existeNifnie(String nifnie) throws SQLException {
        String sql = "select 1 from empleado where nifnie = ?";
        try (PreparedStatement ps = ConexionBD.getConexion().prepareStatement(sql)) {
            ps.setString(1, nifnie);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next();
            }
        }
    }

    // Los siguientes 3 métodos son solo la consulta, luego crearObjeto() determina el tipo de empleado
    public Empleado buscarEmpleado(String usuario, String password) throws SQLException {
        String sql = "select * from empleado where usuario = ? and password = ?";
        try (PreparedStatement ps = ConexionBD.getConexion().prepareStatement(sql)) {
            ps.setString(1, usuario);
            ps.setString(2, password);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? crearObjeto(rs) : null;
            }
        }
    }

    public Empleado buscarCirujano(Long id) throws SQLException {
        String sql = "select * from empleado where id = ?";
        try (PreparedStatement ps = ConexionBD.getConexion().prepareStatement(sql)) {
            ps.setLong(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? crearObjeto(rs) : null;
            }
        }
    }

    public Empleado buscarPorUsuario(String usuario) throws SQLException {
        String sql = "select * from empleado where usuario = ?";
        try (PreparedStatement ps = ConexionBD.getConexion().prepareStatement(sql)) {
            ps.setString(1, usuario);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? crearObjeto(rs) : null;
            }
        }
    }
    
    private Empleado crearObjeto(ResultSet rs) throws SQLException {
        Long id = rs.getLong("id");
        String tipo = rs.getString("tipo");
        Empleado empleado;
        switch (tipo) {
            case "SECRETARIADO" -> {
                Secretariado secretariado = new Secretariado();
                secretariado.setAniosExperiencia(leerAniosExp("select anios_experiencia from secretariado where id_empleado = ?", id));
                empleado = secretariado;
            }
            case "ENFERMERIA" -> {
                Enfermeria enfermeria = new Enfermeria();
                enfermeria.setCategoria(leerCategoria("select categoria from enfermeria where id_empleado = ?", id).charAt(0));
                empleado = enfermeria;
            }
            default -> {
                Cirujano cirujano = new Cirujano();
                cirujano.setEspecialidades(leerEspecialidades(id));
                empleado = cirujano;
            }
        }
        empleado.setId(id);
        empleado.setNombre(rs.getString("nombre"));
        empleado.setApellidos(rs.getString("apellidos"));
        empleado.setTelefono(rs.getString("telefono"));
        empleado.setEmail(rs.getString("email"));
        empleado.setNifnie(rs.getString("nifnie"));
        empleado.setDireccion(rs.getString("direccion"));
        empleado.setUsuario(rs.getString("usuario"));
        empleado.setPassword(rs.getString("password"));
        return empleado;
    }

    private int leerAniosExp(String sql, Long id) throws SQLException {
        try (PreparedStatement ps = ConexionBD.getConexion().prepareStatement(sql)) {
            ps.setLong(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? rs.getInt(1) : 0;
            }
        }
    }

    private String leerCategoria(String sql, Long id) throws SQLException {
        try (PreparedStatement ps = ConexionBD.getConexion().prepareStatement(sql)) {
            ps.setLong(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? rs.getString(1) : " "; // " " para que charAt(0) no falle
            }
        }
    }
    
    private ArrayList<Especialidades> leerEspecialidades(Long idCirujano) throws SQLException {
        ArrayList<Especialidades> especialidades = new ArrayList<>();
        String sql = "select id_especialidad from cirujanoEspecialidad where id_cirujano = ? order by id_especialidad";
        try (PreparedStatement ps = ConexionBD.getConexion().prepareStatement(sql)) {
            ps.setLong(1, idCirujano);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    especialidades.add(Especialidades.values()[rs.getInt(1) - 1]);
                }
            }
        }
        return especialidades;
    }
}
