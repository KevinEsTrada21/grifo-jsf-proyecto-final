package com.utp.service;

import com.utp.dto.CierreTurnoDTO;
import com.utp.dto.LecturaMangueraDTO;
import com.utp.dto.ReglaBonoDTO;

import java.util.ArrayList;
import java.util.List;

// Reglas de negocio del cierre de turno (galones, totales, arqueo y bonos)
// No contiene textos fijos de interfaz: usa códigos y claves de Resource Bundle para soportar i18n (ES/EN)
public class CalculoService {

    public static final double META_VENTAS = 3000.00;
    public static final double BONO_VENTAS = 50.00;
    public static final double BONO_NOCHE = 20.00;
    public static final double TOLERANCIA_FALTANTE = 5.00;

    public static final String ESTADO_CUADRADA = "CUADRADA";
    public static final String ESTADO_SOBRANTE = "SOBRANTE";
    public static final String ESTADO_TOLERANCIA = "TOLERANCIA";
    public static final String ESTADO_FALTANTE = "FALTANTE";

    public static final String TURNO_1 = "TURNO_1";
    public static final String TURNO_2 = "TURNO_2";
    public static final String TURNO_3 = "TURNO_3";

    public void calcular(CierreTurnoDTO c) {
        // 1. Mangueras: galones = actual - anterior (nunca negativo)
        double galGas = 0, solesGas = 0, galDie = 0, solesDie = 0;
        for (LecturaMangueraDTO m : c.getMangueras()) {
            boolean esGasohol = CierreTurnoDTO.GASOHOL.equals(m.getProducto());
            double precio = esGasohol ? c.getPrecioGasohol() : c.getPrecioDiesel();
            double galones = Math.max(0.0, m.getLecturaActual() - m.getLecturaAnterior());
            double total = galones * precio;
            m.setGalones(galones);
            m.setTotal(total);
            if (esGasohol) {
                galGas += galones;
                solesGas += total;
            } else {
                galDie += galones;
                solesDie += total;
            }
        }
        c.setTotalGalonesGasohol(galGas);
        c.setTotalSolesGasohol(solesGas);
        c.setTotalGalonesDiesel(galDie);
        c.setTotalSolesDiesel(solesDie);

        // 2. GLP
        c.setTotalSolesGLP(c.getBalonesGLP() * c.getPrecioGLP());

        // 3. Arqueo de caja
        double ventaTotal = solesGas + solesDie + c.getTotalSolesGLP();
        double recaudado = c.getEfectivo() + c.getDigital();
        double diferencia = recaudado - ventaTotal;
        c.setVentaTotal(ventaTotal);
        c.setTotalRecaudado(recaudado);
        c.setDiferencia(diferencia);

        // 4. Bonos y reglas explicativas internacionalizadas
        c.setReglasBono(generarReglasBono(c));
    }

    public void calcularBonos(CierreTurnoDTO c) {
        double ventaTotal = c.getVentaTotal();
        double bonoVentas = ventaTotal > META_VENTAS ? BONO_VENTAS : 0.0;
        double bonoNocturno = esTurnoNoche(c.getTurno()) ? BONO_NOCHE : 0.0;
        c.setBonoVentas(bonoVentas);
        c.setBonoNocturno(bonoNocturno);

        double diferencia = c.getDiferencia();
        if (diferencia < -TOLERANCIA_FALTANTE) {
            c.setEstadoCaja(ESTADO_FALTANTE);
            c.setBonoTotal(0.0);
        } else {
            if (diferencia > 0.001) {
                c.setEstadoCaja(ESTADO_SOBRANTE);
            } else if (diferencia < -0.001) {
                c.setEstadoCaja(ESTADO_TOLERANCIA);
            } else {
                c.setEstadoCaja(ESTADO_CUADRADA);
            }
            c.setBonoTotal(bonoVentas + bonoNocturno);
        }
    }

    // Devuelve las reglas aplicadas como claves de bundle + parámetros (para traducir en ES o EN)
    public List<ReglaBonoDTO> generarReglasBono(CierreTurnoDTO c) {
        calcularBonos(c);
        List<ReglaBonoDTO> reglas = new ArrayList<>();
        String codigoTurno = normalizarTurno(c.getTurno());

        // 1. Bono por meta de ventas
        if (c.getVentaTotal() > META_VENTAS) {
            reglas.add(new ReglaBonoDTO("regla.bono.ventas.ganado", BONO_VENTAS, c.getVentaTotal()));
        } else {
            reglas.add(new ReglaBonoDTO("regla.bono.ventas.no_ganado", c.getVentaTotal()));
        }

        // 2. Bono por turno nocturno
        if (esTurnoNoche(c.getTurno())) {
            reglas.add(new ReglaBonoDTO("regla.bono.noche.ganado", BONO_NOCHE, "turno." + codigoTurno));
        } else {
            reglas.add(new ReglaBonoDTO("regla.bono.noche.no_ganado", "turno." + codigoTurno));
        }

        // 3. Condición de caja y confirmación de pago
        if (c.getDiferencia() < -TOLERANCIA_FALTANTE) {
            reglas.add(new ReglaBonoDTO("regla.caja.anulado", Math.abs(c.getDiferencia())));
        } else {
            String codigoEstado = normalizarEstadoCaja(c.getEstadoCaja());
            reglas.add(new ReglaBonoDTO("regla.caja.conforme", "estado." + codigoEstado, c.getDiferencia()));
        }

        // 4. Total a percibir
        reglas.add(new ReglaBonoDTO("regla.bono.total", c.getBonoTotal()));

        return reglas;
    }

    public static boolean esTurnoNoche(String turno) {
        if (turno == null) {
            return false;
        }
        String t = turno.trim().toLowerCase();
        return t.equals("turno_3") || t.contains("noche") || t.contains("night") || t.contains("turno 3");
    }

    // Normaliza valores antiguos o nuevos de turno a claves estándar (TURNO_1, TURNO_2, TURNO_3)
    public static String normalizarTurno(String turno) {
        if (turno == null || turno.isBlank()) {
            return TURNO_1;
        }
        String t = turno.trim().toLowerCase();
        if (t.equals("turno_3") || t.contains("noche") || t.contains("night") || t.contains("3")) {
            return TURNO_3;
        }
        if (t.equals("turno_2") || t.contains("tarde") || t.contains("afternoon") || t.contains("2")) {
            return TURNO_2;
        }
        return TURNO_1;
    }

    // Normaliza valores antiguos o nuevos de estado de caja a claves estándar
    public static String normalizarEstadoCaja(String estado) {
        if (estado == null || estado.isBlank()) {
            return ESTADO_CUADRADA;
        }
        String e = estado.trim().toLowerCase();
        if (e.equals("faltante") || e.contains("faltante") || e.contains("descuadrado")) {
            return ESTADO_FALTANTE;
        }
        if (e.equals("sobrante") || e.contains("sobrante")) {
            return ESTADO_SOBRANTE;
        }
        if (e.equals("tolerancia") || e.contains("tolerancia")) {
            return ESTADO_TOLERANCIA;
        }
        return ESTADO_CUADRADA;
    }
}
