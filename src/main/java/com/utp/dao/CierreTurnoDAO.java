package com.utp.dao;

import com.utp.dto.CierreTurnoDTO;
import com.utp.dto.LecturaMangueraDTO;
import com.utp.service.CalculoService;
import com.utp.util.ConexionBD;

import java.sql.Connection;
import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.time.Instant;
import java.time.ZoneId;
import java.util.ArrayList;
import java.util.List;

// DAO (Data Access Object): CRUD completo sobre cierre_turno y lectura_manguera con transacciones ACID
public class CierreTurnoDAO {

    private static final String SQL_INSERT_CIERRE = "INSERT INTO cierre_turno ("
            + "fecha, grifero, turno, precio_gasohol, precio_diesel, precio_glp, balones_glp, total_soles_glp,"
            + " total_galones, venta_total, efectivo, digital, total_recaudado, diferencia, estado_caja, bono)"
            + " VALUES (?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?)";

    private static final String SQL_UPDATE_CIERRE = "UPDATE cierre_turno SET "
            + "fecha = ?, grifero = ?, turno = ?, precio_gasohol = ?, precio_diesel = ?, precio_glp = ?,"
            + " balones_glp = ?, total_soles_glp = ?, total_galones = ?, venta_total = ?, efectivo = ?,"
            + " digital = ?, total_recaudado = ?, diferencia = ?, estado_caja = ?, bono = ?"
            + " WHERE id = ?";

    private static final String SQL_INSERT_LECTURA = "INSERT INTO lectura_manguera ("
            + "cierre_id, producto, codigo, lectura_anterior, lectura_actual, galones, total)"
            + " VALUES (?,?,?,?,?,?,?)";

    private static final String SQL_DELETE_LECTURAS = "DELETE FROM lectura_manguera WHERE cierre_id = ?";
    private static final String SQL_BUSCAR = "SELECT * FROM cierre_turno WHERE id = ?";
    private static final String SQL_LECTURAS = "SELECT * FROM lectura_manguera WHERE cierre_id = ? ORDER BY id";
    private static final String SQL_ELIMINAR = "DELETE FROM cierre_turno WHERE id = ?";

    // Inserta el cierre y sus lecturas en una sola transacción atómica
    public int insertar(CierreTurnoDTO c) throws SQLException {
        try (Connection cn = ConexionBD.getConexion()) {
            cn.setAutoCommit(false);
            try {
                int idGenerado;
                double totalGalones = c.getTotalGalonesGasohol() + c.getTotalGalonesDiesel();
                try (PreparedStatement ps = cn.prepareStatement(SQL_INSERT_CIERRE, Statement.RETURN_GENERATED_KEYS)) {
                    int i = 1;
                    ps.setString(i++, c.getFecha());
                    ps.setString(i++, c.getGrifero());
                    ps.setString(i++, CalculoService.normalizarTurno(c.getTurno()));
                    ps.setDouble(i++, c.getPrecioGasohol());
                    ps.setDouble(i++, c.getPrecioDiesel());
                    ps.setDouble(i++, c.getPrecioGLP());
                    ps.setInt(i++, c.getBalonesGLP());
                    ps.setDouble(i++, c.getTotalSolesGLP());
                    ps.setDouble(i++, totalGalones);
                    ps.setDouble(i++, c.getVentaTotal());
                    ps.setDouble(i++, c.getEfectivo());
                    ps.setDouble(i++, c.getDigital());
                    ps.setDouble(i++, c.getTotalRecaudado());
                    ps.setDouble(i++, c.getDiferencia());
                    ps.setString(i++, CalculoService.normalizarEstadoCaja(c.getEstadoCaja()));
                    ps.setDouble(i++, c.getBonoTotal());
                    ps.executeUpdate();

                    try (ResultSet rs = ps.getGeneratedKeys()) {
                        rs.next();
                        idGenerado = rs.getInt(1);
                    }
                }

                insertarLecturas(cn, idGenerado, c.getMangueras());

                cn.commit();
                c.setId(idGenerado);
                return idGenerado;
            } catch (SQLException e) {
                cn.rollback();
                throw e;
            }
        }
    }

    // Actualiza la cabecera del cierre y reemplaza sus lecturas dentro de una sola transacción ACID
    public boolean actualizar(CierreTurnoDTO c) throws SQLException {
        try (Connection cn = ConexionBD.getConexion()) {
            cn.setAutoCommit(false);
            try {
                int filas;
                double totalGalones = c.getTotalGalonesGasohol() + c.getTotalGalonesDiesel();
                try (PreparedStatement ps = cn.prepareStatement(SQL_UPDATE_CIERRE)) {
                    int i = 1;
                    ps.setString(i++, c.getFecha());
                    ps.setString(i++, c.getGrifero());
                    ps.setString(i++, CalculoService.normalizarTurno(c.getTurno()));
                    ps.setDouble(i++, c.getPrecioGasohol());
                    ps.setDouble(i++, c.getPrecioDiesel());
                    ps.setDouble(i++, c.getPrecioGLP());
                    ps.setInt(i++, c.getBalonesGLP());
                    ps.setDouble(i++, c.getTotalSolesGLP());
                    ps.setDouble(i++, totalGalones);
                    ps.setDouble(i++, c.getVentaTotal());
                    ps.setDouble(i++, c.getEfectivo());
                    ps.setDouble(i++, c.getDigital());
                    ps.setDouble(i++, c.getTotalRecaudado());
                    ps.setDouble(i++, c.getDiferencia());
                    ps.setString(i++, CalculoService.normalizarEstadoCaja(c.getEstadoCaja()));
                    ps.setDouble(i++, c.getBonoTotal());
                    ps.setInt(i, c.getId());
                    filas = ps.executeUpdate();
                }

                if (filas == 0) {
                    cn.rollback();
                    return false;
                }

                try (PreparedStatement psDel = cn.prepareStatement(SQL_DELETE_LECTURAS)) {
                    psDel.setInt(1, c.getId());
                    psDel.executeUpdate();
                }

                insertarLecturas(cn, c.getId(), c.getMangueras());

                cn.commit();
                return true;
            } catch (SQLException e) {
                cn.rollback();
                throw e;
            }
        }
    }

    public CierreTurnoDTO buscarPorId(int id) throws SQLException {
        try (Connection cn = ConexionBD.getConexion();
             PreparedStatement ps = cn.prepareStatement(SQL_BUSCAR)) {
            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                if (!rs.next()) {
                    return null;
                }
                CierreTurnoDTO c = mapearCierre(rs);
                List<LecturaMangueraDTO> lecturas = listarLecturas(cn, id);
                c.setMangueras(lecturas);

                // Corrige el defecto de APF2: separa galones y soles reales de Gasohol y Diesel desde lectura_manguera
                recalcularSubtotalesDesdeLecturas(c, lecturas);
                return c;
            }
        }
    }

    public List<CierreTurnoDTO> listar(String fecha, String grifero) throws SQLException {
        StringBuilder sql = new StringBuilder("SELECT * FROM cierre_turno WHERE 1=1");
        List<Object> params = new ArrayList<>();
        if (fecha != null && !fecha.isBlank()) {
            // Soporta tanto texto ISO 'YYYY-MM-DD' como fechas antiguas guardadas como milisegundos
            sql.append(" AND (fecha = ? OR fecha = ?)");
            params.add(fecha.trim());
            params.add(String.valueOf(Date.valueOf(fecha.trim()).getTime()));
        }
        if (grifero != null && !grifero.isBlank()) {
            sql.append(" AND LOWER(grifero) LIKE ?");
            params.add("%" + grifero.trim().toLowerCase() + "%");
        }
        sql.append(" ORDER BY fecha DESC, id DESC");

        List<CierreTurnoDTO> lista = new ArrayList<>();
        try (Connection cn = ConexionBD.getConexion();
             PreparedStatement ps = cn.prepareStatement(sql.toString())) {
            for (int i = 0; i < params.size(); i++) {
                ps.setObject(i + 1, params.get(i));
            }
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    lista.add(mapearCierre(rs));
                }
            }
        }
        return lista;
    }

    public boolean eliminar(int id) throws SQLException {
        try (Connection cn = ConexionBD.getConexion();
             PreparedStatement ps = cn.prepareStatement(SQL_ELIMINAR)) {
            ps.setInt(1, id);
            return ps.executeUpdate() > 0;
        }
    }

    private void insertarLecturas(Connection cn, int cierreId, List<LecturaMangueraDTO> mangueras) throws SQLException {
        try (PreparedStatement ps = cn.prepareStatement(SQL_INSERT_LECTURA)) {
            for (LecturaMangueraDTO m : mangueras) {
                ps.setInt(1, cierreId);
                ps.setString(2, m.getProducto());
                ps.setString(3, m.getCodigo());
                ps.setDouble(4, m.getLecturaAnterior());
                ps.setDouble(5, m.getLecturaActual());
                ps.setDouble(6, m.getGalones());
                ps.setDouble(7, m.getTotal());
                ps.addBatch();
            }
            ps.executeBatch();
        }
    }

    private List<LecturaMangueraDTO> listarLecturas(Connection cn, int cierreId) throws SQLException {
        List<LecturaMangueraDTO> lista = new ArrayList<>();
        try (PreparedStatement ps = cn.prepareStatement(SQL_LECTURAS)) {
            ps.setInt(1, cierreId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    LecturaMangueraDTO m = new LecturaMangueraDTO(rs.getString("producto"), rs.getString("codigo"));
                    m.setId(rs.getInt("id"));
                    m.setCierreId(cierreId);
                    m.setLecturaActual(rs.getDouble("lectura_actual"));
                    m.setLecturaAnterior(rs.getDouble("lectura_anterior"));
                    m.setGalones(rs.getDouble("galones"));
                    m.setTotal(rs.getDouble("total"));
                    lista.add(m);
                }
            }
        }
        return lista;
    }

    // Recalcula los subtotales por combustible a partir de las lecturas reales guardadas
    private void recalcularSubtotalesDesdeLecturas(CierreTurnoDTO c, List<LecturaMangueraDTO> lecturas) {
        double galGas = 0, solesGas = 0, galDie = 0, solesDie = 0;
        for (LecturaMangueraDTO m : lecturas) {
            if (CierreTurnoDTO.GASOHOL.equalsIgnoreCase(m.getProducto())) {
                galGas += m.getGalones();
                solesGas += m.getTotal();
            } else if (CierreTurnoDTO.DIESEL.equalsIgnoreCase(m.getProducto())) {
                galDie += m.getGalones();
                solesDie += m.getTotal();
            }
        }
        c.setTotalGalonesGasohol(galGas);
        c.setTotalSolesGasohol(solesGas);
        c.setTotalGalonesDiesel(galDie);
        c.setTotalSolesDiesel(solesDie);

        // Si es un registro heredado de APF2 sin precio guardado, inferirlo desde sus lecturas
        if (c.getPrecioGasohol() <= 0 && galGas > 0) {
            c.setPrecioGasohol(Math.round((solesGas / galGas) * 100.0) / 100.0);
        }
        if (c.getPrecioDiesel() <= 0 && galDie > 0) {
            c.setPrecioDiesel(Math.round((solesDie / galDie) * 100.0) / 100.0);
        }
    }

    private CierreTurnoDTO mapearCierre(ResultSet rs) throws SQLException {
        CierreTurnoDTO c = new CierreTurnoDTO();
        c.setId(rs.getInt("id"));
        c.setFecha(leerFechaIso(rs, "fecha"));
        c.setGrifero(rs.getString("grifero"));
        c.setTurno(CalculoService.normalizarTurno(rs.getString("turno")));
        c.setPrecioGasohol(rs.getDouble("precio_gasohol"));
        c.setPrecioDiesel(rs.getDouble("precio_diesel"));
        c.setPrecioGLP(rs.getDouble("precio_glp"));
        c.setBalonesGLP(rs.getInt("balones_glp"));
        c.setTotalSolesGLP(rs.getDouble("total_soles_glp"));
        c.setTotalGalonesGasohol(rs.getDouble("total_galones"));
        c.setTotalGalonesDiesel(0.0);
        c.setVentaTotal(rs.getDouble("venta_total"));
        c.setEfectivo(rs.getDouble("efectivo"));
        c.setDigital(rs.getDouble("digital"));
        c.setTotalRecaudado(rs.getDouble("total_recaudado"));
        c.setDiferencia(rs.getDouble("diferencia"));
        c.setEstadoCaja(CalculoService.normalizarEstadoCaja(rs.getString("estado_caja")));
        c.setBonoTotal(rs.getDouble("bono"));
        String creado = rs.getString("creado_en");
        c.setCreadoEn(creado != null && creado.length() >= 16 ? creado.substring(0, 16) : (creado != null ? creado : ""));
        return c;
    }

    // Lee fechas guardadas tanto como texto 'YYYY-MM-DD' como milisegundos epoch (compatibilidad SQLite)
    private String leerFechaIso(ResultSet rs, String columna) throws SQLException {
        String raw = rs.getString(columna);
        if (raw == null || raw.isBlank()) {
            return "";
        }
        if (raw.matches("\\d+")) {
            long millis = Long.parseLong(raw);
            return Instant.ofEpochMilli(millis).atZone(ZoneId.systemDefault()).toLocalDate().toString();
        }
        return raw.length() >= 10 ? raw.substring(0, 10) : raw;
    }
}
