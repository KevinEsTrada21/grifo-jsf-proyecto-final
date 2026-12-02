package com.utp.util;

import jakarta.faces.application.FacesMessage;
import jakarta.faces.context.FacesContext;

import java.text.MessageFormat;
import java.util.Locale;
import java.util.MissingResourceException;
import java.util.ResourceBundle;

// Utilidad para leer textos del Resource Bundle activo y enviar mensajes JSF internacionalizados
public final class MensajesUtil {

    private static final String BUNDLE_BASE = "i18n.messages";

    private MensajesUtil() {}

    public static String obtenerTexto(String clave, Object... args) {
        Locale locale = obtenerLocaleActivo();
        return obtenerTexto(locale, clave, args);
    }

    public static String obtenerTexto(Locale locale, String clave, Object... args) {
        try {
            ResourceBundle bundle = ResourceBundle.getBundle(BUNDLE_BASE, locale);
            String patron = bundle.getString(clave);
            if (args != null && args.length > 0) {
                return MessageFormat.format(patron, args);
            }
            return patron;
        } catch (MissingResourceException e) {
            return clave;
        }
    }

    public static void agregarInfo(String clave, Object... args) {
        agregarMensaje(FacesMessage.SEVERITY_INFO, clave, args);
    }

    public static void agregarWarn(String clave, Object... args) {
        agregarMensaje(FacesMessage.SEVERITY_WARN, clave, args);
    }

    public static void agregarError(String clave, Object... args) {
        agregarMensaje(FacesMessage.SEVERITY_ERROR, clave, args);
    }

    // Mantiene los mensajes en FlashScope para que sobrevivan a una redirección PRG (faces-redirect=true)
    public static void mantenerMensajesTrasRedirect() {
        FacesContext ctx = FacesContext.getCurrentInstance();
        if (ctx != null) {
            ctx.getExternalContext().getFlash().setKeepMessages(true);
        }
    }

    private static void agregarMensaje(FacesMessage.Severity severidad, String clave, Object... args) {
        FacesContext ctx = FacesContext.getCurrentInstance();
        if (ctx != null) {
            String texto = obtenerTexto(clave, args);
            ctx.addMessage(null, new FacesMessage(severidad, texto, null));
        }
    }

    private static Locale obtenerLocaleActivo() {
        FacesContext ctx = FacesContext.getCurrentInstance();
        if (ctx != null && ctx.getViewRoot() != null && ctx.getViewRoot().getLocale() != null) {
            return ctx.getViewRoot().getLocale();
        }
        return new Locale("es");
    }
}
