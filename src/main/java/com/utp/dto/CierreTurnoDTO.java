package com.utp.dto;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

// DTO: transporta los datos de un cierre de turno entre capas (sin lógica de negocio)
public class CierreTurnoDTO implements Serializable {
    private static final long serialVersionUID = 1L;

    public static final String GASOHOL = "GASOHOL";
    public static final String DIESEL = "DIESEL";

    private int id;

    // Datos generales
    private String fecha;
    private String grifero;
    private String turno;

    // Precios
    private double precioGasohol;
    private double precioDiesel;
    private double precioGLP;

    // Lecturas de mangueras
    private List<LecturaMangueraDTO> mangueras = new ArrayList<>();

    // Totales por producto
    private double totalGalonesGasohol;
    private double totalSolesGasohol;
    private double totalGalonesDiesel;
    private double totalSolesDiesel;
    private int balonesGLP;
    private double totalSolesGLP;

    // Arqueo de caja
    private double ventaTotal;
    private double efectivo;
    private double digital;
    private double totalRecaudado;
    private double diferencia;
    private String estadoCaja;

    // Bonos
    private double bonoVentas;
    private double bonoNocturno;
    private double bonoTotal;
    private List<ReglaBonoDTO> reglasBono = new ArrayList<>();

    private String creadoEn;

    public CierreTurnoDTO() {}

    // Listas filtradas para recorrer en la vista con c:forEach
    public List<LecturaMangueraDTO> getManguerasGasohol() {
        return filtrar(GASOHOL);
    }

    public List<LecturaMangueraDTO> getManguerasDiesel() {
        return filtrar(DIESEL);
    }

    private List<LecturaMangueraDTO> filtrar(String producto) {
        return mangueras.stream()
                .filter(m -> producto.equals(m.getProducto()))
                .collect(Collectors.toList());
    }

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }

    public String getFecha() { return fecha; }
    public void setFecha(String fecha) { this.fecha = fecha; }

    public String getGrifero() { return grifero; }
    public void setGrifero(String grifero) { this.grifero = grifero; }

    public String getTurno() { return turno; }
    public void setTurno(String turno) { this.turno = turno; }

    public double getPrecioGasohol() { return precioGasohol; }
    public void setPrecioGasohol(double precioGasohol) { this.precioGasohol = precioGasohol; }

    public double getPrecioDiesel() { return precioDiesel; }
    public void setPrecioDiesel(double precioDiesel) { this.precioDiesel = precioDiesel; }

    public double getPrecioGLP() { return precioGLP; }
    public void setPrecioGLP(double precioGLP) { this.precioGLP = precioGLP; }

    public List<LecturaMangueraDTO> getMangueras() { return mangueras; }
    public void setMangueras(List<LecturaMangueraDTO> mangueras) { this.mangueras = mangueras; }

    public double getTotalGalonesGasohol() { return totalGalonesGasohol; }
    public void setTotalGalonesGasohol(double totalGalonesGasohol) { this.totalGalonesGasohol = totalGalonesGasohol; }

    public double getTotalSolesGasohol() { return totalSolesGasohol; }
    public void setTotalSolesGasohol(double totalSolesGasohol) { this.totalSolesGasohol = totalSolesGasohol; }

    public double getTotalGalonesDiesel() { return totalGalonesDiesel; }
    public void setTotalGalonesDiesel(double totalGalonesDiesel) { this.totalGalonesDiesel = totalGalonesDiesel; }

    public double getTotalSolesDiesel() { return totalSolesDiesel; }
    public void setTotalSolesDiesel(double totalSolesDiesel) { this.totalSolesDiesel = totalSolesDiesel; }

    public int getBalonesGLP() { return balonesGLP; }
    public void setBalonesGLP(int balonesGLP) { this.balonesGLP = balonesGLP; }

    public double getTotalSolesGLP() { return totalSolesGLP; }
    public void setTotalSolesGLP(double totalSolesGLP) { this.totalSolesGLP = totalSolesGLP; }

    public double getVentaTotal() { return ventaTotal; }
    public void setVentaTotal(double ventaTotal) { this.ventaTotal = ventaTotal; }

    public double getEfectivo() { return efectivo; }
    public void setEfectivo(double efectivo) { this.efectivo = efectivo; }

    public double getDigital() { return digital; }
    public void setDigital(double digital) { this.digital = digital; }

    public double getTotalRecaudado() { return totalRecaudado; }
    public void setTotalRecaudado(double totalRecaudado) { this.totalRecaudado = totalRecaudado; }

    public double getDiferencia() { return diferencia; }
    public void setDiferencia(double diferencia) { this.diferencia = diferencia; }

    public String getEstadoCaja() { return estadoCaja; }
    public void setEstadoCaja(String estadoCaja) { this.estadoCaja = estadoCaja; }

    public double getBonoVentas() { return bonoVentas; }
    public void setBonoVentas(double bonoVentas) { this.bonoVentas = bonoVentas; }

    public double getBonoNocturno() { return bonoNocturno; }
    public void setBonoNocturno(double bonoNocturno) { this.bonoNocturno = bonoNocturno; }

    public double getBonoTotal() { return bonoTotal; }
    public void setBonoTotal(double bonoTotal) { this.bonoTotal = bonoTotal; }

    public List<ReglaBonoDTO> getReglasBono() { return reglasBono; }
    public void setReglasBono(List<ReglaBonoDTO> reglasBono) { this.reglasBono = reglasBono; }

    public double getTotalGalones() { return totalGalonesGasohol + totalGalonesDiesel; }

    public String getCreadoEn() { return creadoEn; }
    public void setCreadoEn(String creadoEn) { this.creadoEn = creadoEn; }
}
