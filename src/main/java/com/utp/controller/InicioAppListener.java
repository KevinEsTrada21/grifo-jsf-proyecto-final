package com.utp.controller;

import com.utp.util.ConexionBD;
import jakarta.servlet.ServletContextEvent;
import jakarta.servlet.ServletContextListener;
import jakarta.servlet.annotation.WebListener;

// Al iniciar la aplicación crea las tablas en SQLite si aún no existen
@WebListener
public class InicioAppListener implements ServletContextListener {

    @Override
    public void contextInitialized(ServletContextEvent sce) {
        try {
            ConexionBD.crearTablasSiNoExisten();
            sce.getServletContext().log("Base de datos SQLite lista (database/grifo.db).");
        } catch (Exception e) {
            sce.getServletContext().log("Error al inicializar SQLite: " + e.getMessage());
        }
    }
}
