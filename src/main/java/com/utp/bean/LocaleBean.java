package com.utp.bean;

import com.utp.dto.ReglaBonoDTO;
import com.utp.service.CalculoService;
import com.utp.util.MensajesUtil;
import jakarta.enterprise.context.SessionScoped;
import jakarta.faces.context.FacesContext;
import jakarta.inject.Named;

import java.io.Serializable;
import java.text.NumberFormat;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.Locale;

// Managed Bean en alcance de sesión: recuerda el idioma (ES/EN) elegido por el usuario durante toda su navegación
@Named("localeBean")
@SessionScoped
public class LocaleBean implements Serializable {
    private static final long serialVersionUID = 1L;

    private Locale locale = new Locale("es");

    public Locale getLocale() {
        return locale;
    }

    public String getIdioma() {
        return locale.getLanguage();
    }

    public boolean isEspanol() {
        return "es".equals(locale.getLanguage());
    }

    public boolean isIngles() {
        return "en".equals(locale.getLanguage());
    }

    // Cambia el idioma en tiempo de ejecución y permanece en la vista actual
    public String cambiarIdioma(String codigo) {
        if ("en".equalsIgnoreCase(codigo)) {
            this.locale = Locale.ENGLISH;
        } else {
            this.locale = new Locale("es");
        }
        FacesContext ctx = FacesContext.getCurrentInstance();
        if (ctx != null && ctx.getViewRoot() != null) {
            ctx.getViewRoot().setLocale(this.locale);
        }
        return null;
    }

    // Formato de fecha legible según idioma: dd/MM/yyyy en ES y MM/dd/yyyy en EN
    public String formatearFecha(String fechaIso) {
        if (fechaIso == null || fechaIso.isBlank()) {
            return "";
        }
        try {
            LocalDate fecha = LocalDate.parse(fechaIso.trim());
            DateTimeFormatter fmt = isIngles()
                    ? DateTimeFormatter.ofPattern("MM/dd/yyyy")
                    : DateTimeFormatter.ofPattern("dd/MM/yyyy");
            return fecha.format(fmt);
        } catch (DateTimeParseException e) {
            return fechaIso;
        }
    }

    // Formato de número decimal con 2 decimales adaptado al Locale (es-PE usa coma o punto estándar; en-US coma/punto)
    public String formatearMonto(double valor) {
        Locale formatoLocale = isIngles() ? Locale.US : new Locale("es", "PE");
        NumberFormat nf = NumberFormat.getNumberInstance(formatoLocale);
        nf.setMinimumFractionDigits(2);
        nf.setMaximumFractionDigits(2);
        return nf.format(valor);
    }

    public String formatearDiferencia(double valor) {
        String signo = valor > 0.001 ? "+" : (valor < -0.001 ? "-" : "");
        return signo + formatearMonto(Math.abs(valor));
    }

    // Traduce el código de turno almacenado en BD (compatible con registros antiguos y nuevos)
    public String traducirTurno(String turno) {
        String codigo = CalculoService.normalizarTurno(turno);
        return MensajesUtil.obtenerTexto(locale, "turno." + codigo);
    }

    // Traduce el código de estado de caja almacenado en BD (compatible con registros antiguos y nuevos)
    public String traducirEstadoCaja(String estado) {
        String codigo = CalculoService.normalizarEstadoCaja(estado);
        return MensajesUtil.obtenerTexto(locale, "estado." + codigo);
    }

    // Formatea dinámicamente cada regla de bono en el idioma activo
    public String formatearRegla(ReglaBonoDTO regla) {
        if (regla == null || regla.getClave() == null) {
            return "";
        }
        Object[] originales = regla.getParametros();
        if (originales == null || originales.length == 0) {
            return MensajesUtil.obtenerTexto(locale, regla.getClave());
        }
        Object[] traducidos = new Object[originales.length];
        for (int i = 0; i < originales.length; i++) {
            Object p = originales[i];
            if (p instanceof Double d) {
                // Si es la regla de caja conforme y segundo parámetro, incluir signo
                if ("regla.caja.conforme".equals(regla.getClave()) && i == 1) {
                    traducidos[i] = formatearDiferencia(d);
                } else {
                    traducidos[i] = formatearMonto(d);
                }
            } else if (p instanceof String s && s.startsWith("turno.")) {
                traducidos[i] = MensajesUtil.obtenerTexto(locale, s);
            } else if (p instanceof String s && s.startsWith("estado.")) {
                traducidos[i] = MensajesUtil.obtenerTexto(locale, s);
            } else {
                traducidos[i] = p;
            }
        }
        return MensajesUtil.obtenerTexto(locale, regla.getClave(), traducidos);
    }

    // Resuelve cualquier texto con parámetros desde EL en las vistas
    public String texto(String clave, Object arg1) {
        return MensajesUtil.obtenerTexto(locale, clave, arg1);
    }

    public String texto2(String clave, Object arg1, Object arg2) {
        return MensajesUtil.obtenerTexto(locale, clave, arg1, arg2);
    }
}
