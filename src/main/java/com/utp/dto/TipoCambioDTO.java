package com.utp.dto;

import java.io.Serializable;

// DTO para la cotización del Tipo de Cambio SUNAT (USD/PEN) obtenida vía API REST
public class TipoCambioDTO implements Serializable {
    private static final long serialVersionUID = 1L;

    private boolean disponible;
    private String compra;
    private String venta;
    private String fecha;

    public static TipoCambioDTO noDisponible() {
        TipoCambioDTO tc = new TipoCambioDTO();
        tc.disponible = false;
        return tc;
    }

    public static TipoCambioDTO ok(String compra, String venta, String fecha) {
        TipoCambioDTO tc = new TipoCambioDTO();
        tc.disponible = true;
        tc.compra = compra;
        tc.venta = venta;
        tc.fecha = fecha;
        return tc;
    }

    public boolean isDisponible() { return disponible; }
    public String getCompra() { return compra; }
    public String getVenta() { return venta; }
    public String getFecha() { return fecha; }
}
