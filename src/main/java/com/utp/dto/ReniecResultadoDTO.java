package com.utp.dto;

import java.io.Serializable;

// Resultado tipado de la consulta a la API REST de RENIEC (incluye clave de bundle para i18n)
public class ReniecResultadoDTO implements Serializable {
    private static final long serialVersionUID = 1L;

    public enum Tipo { EXITO, ADVERTENCIA, ERROR }

    private boolean exito;
    private Tipo tipo;
    private String dni;
    private String nombres;
    private String apellidos;
    private String claveMensaje;
    private Object parametroMensaje;

    public static ReniecResultadoDTO ok(String dni, String nombres, String apellidos) {
        ReniecResultadoDTO r = new ReniecResultadoDTO();
        r.exito = true;
        r.tipo = Tipo.EXITO;
        r.dni = dni;
        r.nombres = nombres;
        r.apellidos = apellidos;
        r.claveMensaje = "api.reniec.exito";
        r.parametroMensaje = dni;
        return r;
    }

    public static ReniecResultadoDTO aviso(String claveMensaje, Object parametro) {
        ReniecResultadoDTO r = new ReniecResultadoDTO();
        r.exito = false;
        r.tipo = Tipo.ADVERTENCIA;
        r.claveMensaje = claveMensaje;
        r.parametroMensaje = parametro;
        return r;
    }

    public static ReniecResultadoDTO error(String claveMensaje, Object parametro) {
        ReniecResultadoDTO r = new ReniecResultadoDTO();
        r.exito = false;
        r.tipo = Tipo.ERROR;
        r.claveMensaje = claveMensaje;
        r.parametroMensaje = parametro;
        return r;
    }

    public boolean isExito() { return exito; }
    public Tipo getTipo() { return tipo; }
    public String getDni() { return dni; }
    public String getNombres() { return nombres; }
    public String getApellidos() { return apellidos; }
    public String getClaveMensaje() { return claveMensaje; }
    public Object getParametroMensaje() { return parametroMensaje; }
}
