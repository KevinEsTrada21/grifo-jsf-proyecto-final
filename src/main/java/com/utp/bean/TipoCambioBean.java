package com.utp.bean;

import com.utp.dto.TipoCambioDTO;
import com.utp.service.TipoCambioService;
import jakarta.annotation.PostConstruct;
import jakarta.enterprise.context.SessionScoped;
import jakarta.inject.Named;

import java.io.Serializable;

// Managed Bean en @SessionScoped: cachea el Tipo de Cambio SUNAT del día durante la sesión para evitar llamadas repetidas
@Named("tipoCambioBean")
@SessionScoped
public class TipoCambioBean implements Serializable {
    private static final long serialVersionUID = 1L;

    private final transient TipoCambioService service = new TipoCambioService();
    private TipoCambioDTO tipoCambio = TipoCambioDTO.noDisponible();

    @PostConstruct
    public void init() {
        actualizar();
    }

    public void actualizar() {
        TipoCambioService svc = service != null ? service : new TipoCambioService();
        this.tipoCambio = svc.consultarTipoCambioHoy();
    }

    public TipoCambioDTO getTipoCambio() {
        return tipoCambio;
    }
}
