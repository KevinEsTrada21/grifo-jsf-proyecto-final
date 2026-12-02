package com.utp.dto;

import java.io.Serializable;

// DTO: transporta los datos de una manguera entre capas (sin lógica)
public class LecturaMangueraDTO implements Serializable {
    private static final long serialVersionUID = 1L;

    private int id;
    private int cierreId;
    private String producto;      // GASOHOL o DIESEL
    private String codigo;        // 1.1, 1.2, 2.1, 2.2
    private double lecturaActual;
    private double lecturaAnterior;
    private double galones;
    private double total;

    public LecturaMangueraDTO() {}

    public LecturaMangueraDTO(String producto, String codigo) {
        this.producto = producto;
        this.codigo = codigo;
    }

    // Nombre del parámetro del formulario, ej: GASOHOL_1_1
    public String getClave() {
        return producto + "_" + codigo.replace(".", "_");
    }

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }

    public int getCierreId() { return cierreId; }
    public void setCierreId(int cierreId) { this.cierreId = cierreId; }

    public String getProducto() { return producto; }
    public void setProducto(String producto) { this.producto = producto; }

    public String getCodigo() { return codigo; }
    public void setCodigo(String codigo) { this.codigo = codigo; }

    public double getLecturaActual() { return lecturaActual; }
    public void setLecturaActual(double lecturaActual) { this.lecturaActual = lecturaActual; }

    public double getLecturaAnterior() { return lecturaAnterior; }
    public void setLecturaAnterior(double lecturaAnterior) { this.lecturaAnterior = lecturaAnterior; }

    public double getGalones() { return galones; }
    public void setGalones(double galones) { this.galones = galones; }

    public double getTotal() { return total; }
    public void setTotal(double total) { this.total = total; }
}
