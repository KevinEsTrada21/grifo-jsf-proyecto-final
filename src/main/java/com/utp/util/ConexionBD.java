package com.utp.util;

import java.io.File;
import java.io.IOException;
import java.io.InputStream;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.HashSet;
import java.util.Properties;
import java.util.Set;

// Clase utilitaria para obtener conexiones JDBC a SQLite (lee -Dgrifo.db.path o db.properties)
public final class ConexionBD {

    private static final Properties CONFIG = new Properties();

    static {
        try (InputStream in = ConexionBD.class.getClassLoader().getResourceAsStream("db.properties")) {
            if (in == null) {
                throw new IllegalStateException("No se encontró db.properties");
            }
            CONFIG.load(in);
            Class.forName("org.sqlite.JDBC");
        } catch (IOException | ClassNotFoundException e) {
            throw new ExceptionInInitializerError(e);
        }
    }

    private ConexionBD() {}

    public static Connection getConexion() throws SQLException {
        // Prioriza la propiedad del sistema (pasada por Tomcat/Cargo) para evitar que la BD se cree dentro de target/
        String rutaProp = System.getProperty("grifo.db.path");
        String url;
        if (rutaProp != null && !rutaProp.isBlank()) {
            File archivoDb = new File(rutaProp);
            File dir = archivoDb.getParentFile();
            if (dir != null && !dir.exists()) {
                dir.mkdirs();
            }
            url = "jdbc:sqlite:" + archivoDb.getAbsolutePath();
        } else {
            url = CONFIG.getProperty("db.url", "jdbc:sqlite:database/grifo.db");
            if (url.contains("database/")) {
                File dir = new File("database");
                if (!dir.exists()) {
                    dir.mkdirs();
                }
            }
        }

        Connection cn = DriverManager.getConnection(url);

        // Habilitar soporte para Foreign Keys en SQLite (por defecto viene deshabilitado)
        try (Statement st = cn.createStatement()) {
            st.execute("PRAGMA foreign_keys = ON;");
        }

        return cn;
    }

    // Crea las tablas y agrega columnas nuevas si se trata de una BD creada con la versión APF2
    public static void crearTablasSiNoExisten() throws SQLException {
        String tablaGrifero = "CREATE TABLE IF NOT EXISTS grifero ("
                + " id INTEGER PRIMARY KEY AUTOINCREMENT,"
                + " dni VARCHAR(8) NOT NULL UNIQUE,"
                + " nombres VARCHAR(100) NOT NULL,"
                + " apellidos VARCHAR(100) NOT NULL,"
                + " turno_habitual VARCHAR(30) NOT NULL DEFAULT 'TURNO_1',"
                + " creado_en TIMESTAMP DEFAULT CURRENT_TIMESTAMP"
                + ")";

        String tablaCierre = "CREATE TABLE IF NOT EXISTS cierre_turno ("
                + " id INTEGER PRIMARY KEY AUTOINCREMENT,"
                + " fecha TEXT NOT NULL,"
                + " grifero VARCHAR(100) NOT NULL,"
                + " turno VARCHAR(30) NOT NULL,"
                + " precio_gasohol DECIMAL(10,2) NOT NULL DEFAULT 21.09,"
                + " precio_diesel DECIMAL(10,2) NOT NULL DEFAULT 24.49,"
                + " precio_glp DECIMAL(10,2) NOT NULL DEFAULT 48.00,"
                + " balones_glp INTEGER NOT NULL DEFAULT 0,"
                + " total_soles_glp DECIMAL(10,2) NOT NULL DEFAULT 0,"
                + " total_galones DECIMAL(10,2) NOT NULL DEFAULT 0,"
                + " venta_total DECIMAL(10,2) NOT NULL DEFAULT 0,"
                + " efectivo DECIMAL(10,2) NOT NULL DEFAULT 0,"
                + " digital DECIMAL(10,2) NOT NULL DEFAULT 0,"
                + " total_recaudado DECIMAL(10,2) NOT NULL DEFAULT 0,"
                + " diferencia DECIMAL(10,2) NOT NULL DEFAULT 0,"
                + " estado_caja VARCHAR(30) NOT NULL,"
                + " bono DECIMAL(10,2) NOT NULL DEFAULT 0,"
                + " creado_en TIMESTAMP DEFAULT CURRENT_TIMESTAMP"
                + ")";

        String tablaLectura = "CREATE TABLE IF NOT EXISTS lectura_manguera ("
                + " id INTEGER PRIMARY KEY AUTOINCREMENT,"
                + " cierre_id INT NOT NULL,"
                + " producto VARCHAR(20) NOT NULL,"
                + " codigo VARCHAR(10) NOT NULL,"
                + " lectura_anterior DECIMAL(10,2) DEFAULT 0,"
                + " lectura_actual DECIMAL(10,2) DEFAULT 0,"
                + " galones DECIMAL(10,2) DEFAULT 0,"
                + " total DECIMAL(10,2) DEFAULT 0,"
                + " CONSTRAINT fk_lectura_cierre FOREIGN KEY (cierre_id)"
                + "   REFERENCES cierre_turno(id) ON DELETE CASCADE"
                + ")";

        try (Connection cn = getConexion(); Statement st = cn.createStatement()) {
            st.execute(tablaGrifero);
            st.execute(tablaCierre);
            st.execute(tablaLectura);
            asegurarColumnasCierre(cn);
        }
    }

    // Migración segura para bases de datos existentes de la versión APF2 (JSP)
    private static void asegurarColumnasCierre(Connection cn) throws SQLException {
        Set<String> columnas = new HashSet<>();
        try (Statement st = cn.createStatement();
             ResultSet rs = st.executeQuery("PRAGMA table_info(cierre_turno)")) {
            while (rs.next()) {
                columnas.add(rs.getString("name").toLowerCase());
            }
        }
        try (Statement st = cn.createStatement()) {
            if (!columnas.contains("precio_gasohol")) {
                st.execute("ALTER TABLE cierre_turno ADD COLUMN precio_gasohol DECIMAL(10,2) NOT NULL DEFAULT 21.09");
            }
            if (!columnas.contains("precio_diesel")) {
                st.execute("ALTER TABLE cierre_turno ADD COLUMN precio_diesel DECIMAL(10,2) NOT NULL DEFAULT 24.49");
            }
            if (!columnas.contains("precio_glp")) {
                st.execute("ALTER TABLE cierre_turno ADD COLUMN precio_glp DECIMAL(10,2) NOT NULL DEFAULT 48.00");
            }
            if (!columnas.contains("balones_glp")) {
                st.execute("ALTER TABLE cierre_turno ADD COLUMN balones_glp INTEGER NOT NULL DEFAULT 0");
            }
            if (!columnas.contains("total_soles_glp")) {
                st.execute("ALTER TABLE cierre_turno ADD COLUMN total_soles_glp DECIMAL(10,2) NOT NULL DEFAULT 0");
            }
        }
    }
}
