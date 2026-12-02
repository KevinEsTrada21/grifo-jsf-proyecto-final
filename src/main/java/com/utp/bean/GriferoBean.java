package com.utp.bean;

import com.utp.dto.GriferoDTO;
import com.utp.dto.ReniecResultadoDTO;
import com.utp.facade.GriferoFacade;
import com.utp.service.CalculoService;
import com.utp.util.MensajesUtil;
import jakarta.annotation.PostConstruct;
import jakarta.faces.view.ViewScoped;
import jakarta.inject.Named;

import java.io.Serializable;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

// Managed Bean en @ViewScoped: gestiona el CRUD de gríferos y la consulta en vivo a la API REST de RENIEC
@Named("griferoBean")
@ViewScoped
public class GriferoBean implements Serializable {
    private static final long serialVersionUID = 1L;

    private final transient GriferoFacade facade = new GriferoFacade();

    private GriferoDTO actual;
    private List<GriferoDTO> griferos = new ArrayList<>();
    private boolean editando;

    @PostConstruct
    public void init() {
        nuevoFormulario();
        cargarLista();
    }

    private void nuevoFormulario() {
        this.actual = new GriferoDTO();
        this.actual.setTurnoHabitual(CalculoService.TURNO_1);
        this.editando = false;
    }

    public void cargarLista() {
        try {
            this.griferos = obtenerFacade().listar();
        } catch (SQLException e) {
            this.griferos = new ArrayList<>();
            MensajesUtil.agregarError("error.bd");
        }
    }

    // Consume la API REST de RENIEC (Decolecta) y autocompleta nombres y apellidos
    // Si la API falla, informa el motivo y permite llenar los campos manualmente
    public void consultarReniec() {
        ReniecResultadoDTO res = obtenerFacade().consultarReniec(this.actual.getDni());
        if (res.isExito()) {
            this.actual.setNombres(res.getNombres());
            this.actual.setApellidos(res.getApellidos());
            MensajesUtil.agregarInfo(res.getClaveMensaje(), res.getParametroMensaje());
        } else if (res.getTipo() == ReniecResultadoDTO.Tipo.ADVERTENCIA) {
            if (res.getParametroMensaje() != null) {
                MensajesUtil.agregarWarn(res.getClaveMensaje(), res.getParametroMensaje());
            } else {
                MensajesUtil.agregarWarn(res.getClaveMensaje());
            }
        } else {
            if (res.getParametroMensaje() != null) {
                MensajesUtil.agregarError(res.getClaveMensaje(), res.getParametroMensaje());
            } else {
                MensajesUtil.agregarError(res.getClaveMensaje());
            }
        }
    }

    public String guardar() {
        String dniLimpio = this.actual.getDni() != null ? this.actual.getDni().trim() : "";
        this.actual.setDni(dniLimpio);

        try {
            GriferoDTO existente = obtenerFacade().buscarPorDni(dniLimpio);
            if (existente != null && (!editando || existente.getId() != this.actual.getId())) {
                MensajesUtil.agregarError("griferos.msg.dni_duplicado", dniLimpio);
                return null;
            }

            if (editando) {
                obtenerFacade().actualizar(this.actual);
                MensajesUtil.agregarInfo("griferos.msg.actualizado", this.actual.getNombreCompleto());
            } else {
                obtenerFacade().registrar(this.actual);
                MensajesUtil.agregarInfo("griferos.msg.guardado", this.actual.getNombreCompleto());
            }
            nuevoFormulario();
            cargarLista();
        } catch (SQLException e) {
            MensajesUtil.agregarError("error.bd");
        }
        return null;
    }

    public void editar(GriferoDTO g) {
        GriferoDTO copia = new GriferoDTO();
        copia.setId(g.getId());
        copia.setDni(g.getDni());
        copia.setNombres(g.getNombres());
        copia.setApellidos(g.getApellidos());
        copia.setTurnoHabitual(g.getTurnoHabitual());
        this.actual = copia;
        this.editando = true;
    }

    public void cancelarEdicion() {
        nuevoFormulario();
    }

    public String eliminar(int id) {
        try {
            if (obtenerFacade().eliminar(id)) {
                MensajesUtil.agregarInfo("griferos.msg.eliminado");
                if (editando && this.actual.getId() == id) {
                    nuevoFormulario();
                }
            }
            cargarLista();
        } catch (SQLException e) {
            MensajesUtil.agregarError("error.bd");
        }
        return null;
    }

    private GriferoFacade obtenerFacade() {
        return facade != null ? facade : new GriferoFacade();
    }

    public GriferoDTO getActual() { return actual; }
    public void setActual(GriferoDTO actual) { this.actual = actual; }

    public List<GriferoDTO> getGriferos() { return griferos; }
    public boolean isEditando() { return editando; }
}
