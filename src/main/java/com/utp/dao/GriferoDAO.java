package com.utp.dao;

import com.utp.dto.GriferoDTO;
import com.utp.service.CalculoService;
import com.utp.util.ConexionBD;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;

// DAO del catálogo de Gríferos: CRUD completo con PreparedStatement
public class GriferoDAO {

    private static final String SQL_LISTAR = "SELECT * FROM grifero ORDER BY apellidos ASC, nombres ASC";
    private static final String SQL_BUSCAR_ID = "SELECT * FROM grifero WHERE id = ?";
    private static final String SQL_BUSCAR_DNI = "SELECT * FROM grifero WHERE dni = ?";
    private static final String SQL_INSERT = "INSERT INTO grifero (dni, nombres, apellidos, turno_habitual) VALUES (?,?,?,?)";
    private static final String SQL_UPDATE = "UPDATE grifero SET dni = ?, nombres = ?, apellidos = ?, turno_habitual = ? WHERE id = ?";
    private static final String SQL_DELETE = "DELETE FROM grifero WHERE id = ?";

    public List<GriferoDTO> listar() throws SQLException {
        List<GriferoDTO> lista = new ArrayList<>();
        try (Connection cn = ConexionBD.getConexion();
             PreparedStatement ps = cn.prepareStatement(SQL_LISTAR);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                lista.add(mapear(rs));
            }
        }
        return lista;
    }

    public GriferoDTO buscarPorId(int id) throws SQLException {
        try (Connection cn = ConexionBD.getConexion();
             PreparedStatement ps = cn.prepareStatement(SQL_BUSCAR_ID)) {
            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? mapear(rs) : null;
            }
        }
    }

    public GriferoDTO buscarPorDni(String dni) throws SQLException {
        try (Connection cn = ConexionBD.getConexion();
             PreparedStatement ps = cn.prepareStatement(SQL_BUSCAR_DNI)) {
            ps.setString(1, dni);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? mapear(rs) : null;
            }
        }
    }

    public int insertar(GriferoDTO g) throws SQLException {
        try (Connection cn = ConexionBD.getConexion();
             PreparedStatement ps = cn.prepareStatement(SQL_INSERT, Statement.RETURN_GENERATED_KEYS)) {
            ps.setString(1, g.getDni().trim());
            ps.setString(2, g.getNombres().trim());
            ps.setString(3, g.getApellidos().trim());
            ps.setString(4, CalculoService.normalizarTurno(g.getTurnoHabitual()));
            ps.executeUpdate();
            try (ResultSet rs = ps.getGeneratedKeys()) {
                if (rs.next()) {
                    int id = rs.getInt(1);
                    g.setId(id);
                    return id;
                }
            }
        }
        return 0;
    }

    public boolean actualizar(GriferoDTO g) throws SQLException {
        try (Connection cn = ConexionBD.getConexion();
             PreparedStatement ps = cn.prepareStatement(SQL_UPDATE)) {
            ps.setString(1, g.getDni().trim());
            ps.setString(2, g.getNombres().trim());
            ps.setString(3, g.getApellidos().trim());
            ps.setString(4, CalculoService.normalizarTurno(g.getTurnoHabitual()));
            ps.setInt(5, g.getId());
            return ps.executeUpdate() > 0;
        }
    }

    public boolean eliminar(int id) throws SQLException {
        try (Connection cn = ConexionBD.getConexion();
             PreparedStatement ps = cn.prepareStatement(SQL_DELETE)) {
            ps.setInt(1, id);
            return ps.executeUpdate() > 0;
        }
    }

    private GriferoDTO mapear(ResultSet rs) throws SQLException {
        GriferoDTO g = new GriferoDTO();
        g.setId(rs.getInt("id"));
        g.setDni(rs.getString("dni"));
        g.setNombres(rs.getString("nombres"));
        g.setApellidos(rs.getString("apellidos"));
        g.setTurnoHabitual(CalculoService.normalizarTurno(rs.getString("turno_habitual")));
        String creado = rs.getString("creado_en");
        g.setCreadoEn(creado != null && creado.length() >= 16 ? creado.substring(0, 16) : (creado != null ? creado : ""));
        return g;
    }
}
