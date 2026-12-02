package com.utp.dto;

import java.io.Serializable;

// DTO inmutable para representar una regla de bono usando clave de Resource Bundle + parámetros
// Permite que las explicaciones de bonos se traduzcan en vivo entre español e inglés
public class ReglaBonoDTO implements Serializable {
    private static final long serialVersionUID = 1L;

    private String clave;
    private Object[] parametros;

    public ReglaBonoDTO() {}

    public ReglaBonoDTO(String clave, Object... parametros) {
        this.clave = clave;
        this.parametros = parametros;
    }

    public String getClave() {
        return clave;
    }

    public void setClave(String clave) {
        this.clave = clave;
    }

    public Object[] getParametros() {
        return parametros;
    }

    public void setParametros(Object[] parametros) {
        this.parametros = parametros;
    }
}
