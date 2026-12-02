package com.utp.service;

import java.io.File;
import java.io.FileInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.util.Properties;

// Lee en tiempo de ejecución el token de la API desde config.properties (archivo privado fuera de Git)
// Nunca expone ni imprime el token en consola o mensajes de error
public final class ConfigApiUtil {

    private static final String CLAVE_TOKEN = "decolecta.token";
    private static final String PLACEHOLDER = "sk_TU_TOKEN_AQUI";

    private ConfigApiUtil() {}

    public static String obtenerTokenDecolecta() {
        Properties props = cargarPropiedades();
        if (props == null) {
            return null;
        }
        String token = props.getProperty(CLAVE_TOKEN);
        if (token == null) {
            return null;
        }
        token = token.trim();
        if (token.isEmpty() || PLACEHOLDER.equalsIgnoreCase(token)) {
            return null;
        }
        return token;
    }

    private static Properties cargarPropiedades() {
        // 1. Ruta absoluta recibida por propiedad del sistema (Tomcat / Cargo)
        String rutaSistema = System.getProperty("grifo.config.path");
        if (rutaSistema != null && !rutaSistema.isBlank()) {
            Properties p = leerArchivo(new File(rutaSistema));
            if (p != null) {
                return p;
            }
        }

        // 2. Archivo config.properties en el directorio de trabajo actual
        Properties local = leerArchivo(new File("config.properties"));
        if (local != null) {
            return local;
        }

        // 3. Respaldo desde el classpath si fue empaquetado localmente
        try (InputStream in = ConfigApiUtil.class.getClassLoader().getResourceAsStream("config.properties")) {
            if (in != null) {
                Properties p = new Properties();
                p.load(in);
                return p;
            }
        } catch (IOException ignored) {
            // Se manejará como token faltante
        }
        return null;
    }

    private static Properties leerArchivo(File archivo) {
        if (archivo == null || !archivo.isFile()) {
            return null;
        }
        try (InputStream in = new FileInputStream(archivo)) {
            Properties p = new Properties();
            p.load(in);
            return p;
        } catch (IOException ignored) {
            return null;
        }
    }
}
