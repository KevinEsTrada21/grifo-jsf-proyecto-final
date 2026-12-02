package com.utp.bean;

import com.utp.dto.CierreTurnoDTO;
import com.utp.facade.CierreFacade;
import com.utp.util.MensajesUtil;
import jakarta.annotation.PostConstruct;
import jakarta.faces.view.ViewScoped;
import jakarta.inject.Named;

import java.io.Serializable;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

// Managed Bean en @ViewScoped para listar, filtrar y eliminar cierres de turno sin perder filtros en la vista
@Named("historialBean")
@ViewScoped
public class HistorialBean implements Serializable {
    private static final long serialVersionUID = 1L;

    private final transient CierreFacade facade = new CierreFacade();

    private String filtroFecha;
    private String filtroGrifero;
    private List<CierreTurnoDTO> cierres = new ArrayList<>();
    private double sumaVentas;
    private double sumaBonos;

    @PostConstruct
    public void init() {
        buscar();
    }

    public void buscar() {
        try {
            this.cierres = obtenerFacade().listarHistorial(filtroFecha, filtroGrifero);
            recalcularResumen();
        } catch (SQLException e) {
            this.cierres = new ArrayList<>();
            this.sumaVentas = 0.0;
            this.sumaBonos = 0.0;
            MensajesUtil.agregarError("error.bd");
        }
    }

    public void limpiarFiltros() {
        this.filtroFecha = null;
        this.filtroGrifero = null;
        buscar();
    }

    public String eliminar(int id) {
        try {
            if (obtenerFacade().eliminar(id)) {
                MensajesUtil.agregarInfo("historial.msg.eliminado", id);
            } else {
                MensajesUtil.agregarWarn("cierre.msg.no_encontrado");
            }
            buscar();
        } catch (SQLException e) {
            MensajesUtil.agregarError("error.bd");
        }
        return null;
    }

    private void recalcularResumen() {
        double ventas = 0.0;
        double bonos = 0.0;
        for (CierreTurnoDTO c : cierres) {
            ventas += c.getVentaTotal();
            bonos += c.getBonoTotal();
        }
        this.sumaVentas = ventas;
        this.sumaBonos = bonos;
    }

    private CierreFacade obtenerFacade() {
        return facade != null ? facade : new CierreFacade();
    }

    public String getFiltroFecha() { return filtroFecha; }
    public void setFiltroFecha(String filtroFecha) { this.filtroFecha = filtroFecha; }

    public String getFiltroGrifero() { return filtroGrifero; }
    public void setFiltroGrifero(String filtroGrifero) { this.filtroGrifero = filtroGrifero; }

    public List<CierreTurnoDTO> getCierres() { return cierres; }
    public int getCantidadCierres() { return cierres != null ? cierres.size() : 0; }
    public double getSumaVentas() { return sumaVentas; }
    public double getSumaBonos() { return sumaBonos; }
}
