package com.utp.dto;

import java.io.Serializable;

// DTO del catálogo de gríferos / operadores de la estación
public class GriferoDTO implements Serializable {
    private static final long serialVersionUID = 1L;

    private int id;
    private String dni;
    private String nombres;
    private String apellidos;
    private String turnoHabitual;
    private String creadoEn;

    public GriferoDTO() {}

    public GriferoDTO(String dni, String nombres, String apellidos, String turnoHabitual) {
        this.dni = dni;
        this.nombres = nombres;
        this.apellidos = apellidos;
        this.turnoHabitual = turnoHabitual;
    }

    // Devuelve "Nombres Apellidos" formateado para mostrar en tablas y selectores
    public String getNombreCompleto() {
        String n = nombres != null ? nombres.trim() : "";
        String a = apellidos != null ? apellidos.trim() : "";
        return (n + " " + a).trim();
    }

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }

    public String getDni() { return dni; }
    public void setDni(String dni) { this.dni = dni; }

    public String getNombres() { return nombres; }
    public void setNombres(String nombres) { this.nombres = nombres; }

    public String getApellidos() { return apellidos; }
    public void setApellidos(String apellidos) { this.apellidos = apellidos; }

    public String getTurnoHabitual() { return turnoHabitual; }
    public void setTurnoHabitual(String turnoHabitual) { this.turnoHabitual = turnoHabitual; }

    public String getCreadoEn() { return creadoEn; }
    public void setCreadoEn(String creadoEn) { this.creadoEn = creadoEn; }
}
