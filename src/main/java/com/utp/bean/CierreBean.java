package com.utp.bean;

import com.utp.dto.CierreTurnoDTO;
import com.utp.dto.GriferoDTO;
import com.utp.dto.LecturaMangueraDTO;
import com.utp.facade.CierreFacade;
import com.utp.facade.GriferoFacade;
import com.utp.util.MensajesUtil;
import jakarta.annotation.PostConstruct;
import jakarta.faces.view.ViewScoped;
import jakarta.inject.Named;

import java.io.Serializable;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

// Managed Bean en @ViewScoped: mantiene el estado del formulario mientras el usuario recalcula con f:ajax
@Named("cierreBean")
@ViewScoped
public class CierreBean implements Serializable {
    private static final long serialVersionUID = 1L;

    private final transient CierreFacade facade = new CierreFacade();
    private final transient GriferoFacade griferoFacade = new GriferoFacade();

    private CierreTurnoDTO cierre;
    private List<GriferoDTO> griferosDisponibles = new ArrayList<>();

    @PostConstruct
    public void init() {
        cargarGriferos();
        reiniciarFormulario();
    }

    private void cargarGriferos() {
        try {
            this.griferosDisponibles = obtenerGriferoFacade().listar();
        } catch (SQLException e) {
            this.griferosDisponibles = new ArrayList<>();
        }
    }

    private void reiniciarFormulario() {
        this.cierre = obtenerFacade().nuevoCierre();
        obtenerFacade().calcular(this.cierre);
    }

    // Al elegir un grifero en la lista, sugiere automáticamente su turno habitual y recalcula bonos
    public void alSeleccionarGrifero() {
        if (this.cierre != null && this.cierre.getGrifero() != null) {
            for (GriferoDTO g : griferosDisponibles) {
                if (g.getNombreCompleto().equals(this.cierre.getGrifero())) {
                    this.cierre.setTurno(g.getTurnoHabitual());
                    break;
                }
            }
            recalcular();
        }
    }

    // Recalcula galones, totales, arqueo y bonos en el servidor (reemplaza el JavaScript del APF2)
    public void recalcular() {
        obtenerFacade().calcular(this.cierre);
    }

    public String limpiar() {
        reiniciarFormulario();
        MensajesUtil.agregarInfo("cierre.msg.limpiado");
        return null;
    }

    public String guardar() {
        if (!validarLecturas()) {
            return null;
        }
        try {
            int idGenerado = obtenerFacade().calcularYGuardar(this.cierre);
            MensajesUtil.agregarInfo("cierre.msg.guardado", idGenerado, this.cierre.getGrifero());
            MensajesUtil.mantenerMensajesTrasRedirect();
            // Patrón Post-Redirect-Get (PRG) hacia la pantalla de detalle
            return "/detalle.xhtml?id=" + idGenerado + "&faces-redirect=true";
        } catch (SQLException e) {
            MensajesUtil.agregarError("error.bd");
            return null;
        }
    }

    private boolean validarLecturas() {
        boolean valido = true;
        for (LecturaMangueraDTO m : cierre.getMangueras()) {
            if (m.getLecturaActual() > 0 && m.getLecturaActual() < m.getLecturaAnterior()) {
                MensajesUtil.agregarError("val.lectura.menor", m.getCodigo(), m.getProducto());
                valido = false;
            }
        }
        return valido;
    }

    public List<String> getOpcionesGriferos() {
        List<String> nombres = new ArrayList<>();
        for (GriferoDTO g : griferosDisponibles) {
            nombres.add(g.getNombreCompleto());
        }
        return nombres;
    }

    private CierreFacade obtenerFacade() {
        return facade != null ? facade : new CierreFacade();
    }

    private GriferoFacade obtenerGriferoFacade() {
        return griferoFacade != null ? griferoFacade : new GriferoFacade();
    }

    public CierreTurnoDTO getCierre() { return cierre; }
    public void setCierre(CierreTurnoDTO cierre) { this.cierre = cierre; }
    public List<GriferoDTO> getGriferosDisponibles() { return griferosDisponibles; }
}
