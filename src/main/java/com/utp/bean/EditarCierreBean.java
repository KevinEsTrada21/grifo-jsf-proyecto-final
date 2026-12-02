package com.utp.bean;

import com.utp.dto.CierreTurnoDTO;
import com.utp.dto.GriferoDTO;
import com.utp.dto.LecturaMangueraDTO;
import com.utp.facade.CierreFacade;
import com.utp.facade.GriferoFacade;
import com.utp.util.MensajesUtil;
import jakarta.faces.view.ViewScoped;
import jakarta.inject.Named;

import java.io.Serializable;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

// Managed Bean en @ViewScoped para editar un cierre existente (completa la U del CRUD con transacción ACID)
@Named("editarCierreBean")
@ViewScoped
public class EditarCierreBean implements Serializable {
    private static final long serialVersionUID = 1L;

    private final transient CierreFacade facade = new CierreFacade();
    private final transient GriferoFacade griferoFacade = new GriferoFacade();

    private Integer id;
    private CierreTurnoDTO cierre;
    private List<GriferoDTO> griferosDisponibles = new ArrayList<>();

    // Invocado por f:viewAction al abrir editar.xhtml?id=...
    public String cargar() {
        if (this.cierre != null && this.id != null && this.cierre.getId() == this.id) {
            return null;
        }
        if (id == null || id <= 0) {
            MensajesUtil.agregarWarn("cierre.msg.no_encontrado");
            MensajesUtil.mantenerMensajesTrasRedirect();
            return "/historial.xhtml?faces-redirect=true";
        }
        try {
            this.griferosDisponibles = obtenerGriferoFacade().listar();
            CierreTurnoDTO encontrado = obtenerFacade().buscarPorId(id);
            if (encontrado == null) {
                MensajesUtil.agregarWarn("cierre.msg.no_encontrado");
                MensajesUtil.mantenerMensajesTrasRedirect();
                return "/historial.xhtml?faces-redirect=true";
            }
            asegurarManguerasBase(encontrado);
            obtenerFacade().calcular(encontrado);
            this.cierre = encontrado;
            return null;
        } catch (SQLException e) {
            MensajesUtil.agregarError("error.bd");
            MensajesUtil.mantenerMensajesTrasRedirect();
            return "/historial.xhtml?faces-redirect=true";
        }
    }

    public void alSeleccionarGrifero() {
        // En edición no sobrescribimos el turno original automáticamente para respetar el turno del cierre editado
        recalcular();
    }

    public void recalcular() {
        if (this.cierre != null) {
            obtenerFacade().calcular(this.cierre);
        }
    }

    public String actualizar() {
        if (this.cierre == null) {
            return "/historial.xhtml?faces-redirect=true";
        }
        if (!validarLecturas()) {
            return null;
        }
        try {
            boolean ok = obtenerFacade().calcularYActualizar(this.cierre);
            if (ok) {
                MensajesUtil.agregarInfo("cierre.msg.actualizado", this.cierre.getId());
                MensajesUtil.mantenerMensajesTrasRedirect();
                return "/detalle.xhtml?id=" + this.cierre.getId() + "&faces-redirect=true";
            }
            MensajesUtil.agregarWarn("cierre.msg.no_encontrado");
            MensajesUtil.mantenerMensajesTrasRedirect();
            return "/historial.xhtml?faces-redirect=true";
        } catch (SQLException e) {
            MensajesUtil.agregarError("error.bd");
            return null;
        }
    }

    // Incluye el grifero original si proviene de un cierre histórico que no está en el catálogo actual
    public List<String> getOpcionesGriferos() {
        List<String> nombres = new ArrayList<>();
        for (GriferoDTO g : griferosDisponibles) {
            nombres.add(g.getNombreCompleto());
        }
        if (this.cierre != null && this.cierre.getGrifero() != null
                && !this.cierre.getGrifero().isBlank()
                && !nombres.contains(this.cierre.getGrifero())) {
            nombres.add(0, this.cierre.getGrifero());
        }
        return nombres;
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

    private void asegurarManguerasBase(CierreTurnoDTO c) {
        for (String cod : CierreFacade.MANGUERAS_GASOHOL) {
            boolean existe = c.getMangueras().stream()
                    .anyMatch(m -> CierreTurnoDTO.GASOHOL.equals(m.getProducto()) && cod.equals(m.getCodigo()));
            if (!existe) {
                c.getMangueras().add(new LecturaMangueraDTO(CierreTurnoDTO.GASOHOL, cod));
            }
        }
        for (String cod : CierreFacade.MANGUERAS_DIESEL) {
            boolean existe = c.getMangueras().stream()
                    .anyMatch(m -> CierreTurnoDTO.DIESEL.equals(m.getProducto()) && cod.equals(m.getCodigo()));
            if (!existe) {
                c.getMangueras().add(new LecturaMangueraDTO(CierreTurnoDTO.DIESEL, cod));
            }
        }
    }

    private CierreFacade obtenerFacade() {
        return facade != null ? facade : new CierreFacade();
    }

    private GriferoFacade obtenerGriferoFacade() {
        return griferoFacade != null ? griferoFacade : new GriferoFacade();
    }

    public Integer getId() { return id; }
    public void setId(Integer id) { this.id = id; }

    public CierreTurnoDTO getCierre() { return cierre; }
    public void setCierre(CierreTurnoDTO cierre) { this.cierre = cierre; }
}
