package com.utp.bean;

import com.utp.dto.CierreTurnoDTO;
import com.utp.facade.CierreFacade;
import com.utp.util.MensajesUtil;
import jakarta.faces.view.ViewScoped;
import jakarta.inject.Named;

import java.io.Serializable;
import java.sql.SQLException;

// Managed Bean en @ViewScoped para mostrar el detalle completo de un cierre cargado por parámetro GET (f:viewParam)
@Named("detalleBean")
@ViewScoped
public class DetalleBean implements Serializable {
    private static final long serialVersionUID = 1L;

    private final transient CierreFacade facade = new CierreFacade();

    private Integer id;
    private CierreTurnoDTO cierre;

    // Invocado por f:viewAction al entrar a detalle.xhtml?id=...
    public String cargar() {
        if (id == null || id <= 0) {
            MensajesUtil.agregarWarn("cierre.msg.no_encontrado");
            MensajesUtil.mantenerMensajesTrasRedirect();
            return "/historial.xhtml?faces-redirect=true";
        }
        try {
            this.cierre = obtenerFacade().buscarPorId(id);
            if (this.cierre == null) {
                MensajesUtil.agregarWarn("cierre.msg.no_encontrado");
                MensajesUtil.mantenerMensajesTrasRedirect();
                return "/historial.xhtml?faces-redirect=true";
            }
            return null;
        } catch (SQLException e) {
            MensajesUtil.agregarError("error.bd");
            MensajesUtil.mantenerMensajesTrasRedirect();
            return "/historial.xhtml?faces-redirect=true";
        }
    }

    private CierreFacade obtenerFacade() {
        return facade != null ? facade : new CierreFacade();
    }

    public Integer getId() { return id; }
    public void setId(Integer id) { this.id = id; }

    public CierreTurnoDTO getCierre() { return cierre; }
}
