package com.utp.facade;

import com.utp.dao.CierreTurnoDAO;
import com.utp.dto.CierreTurnoDTO;
import com.utp.dto.LecturaMangueraDTO;
import com.utp.service.CalculoService;

import java.sql.SQLException;
import java.time.LocalDate;
import java.util.List;

// Façade: punto único de entrada para los controladores (oculta la lógica de cálculo y persistencia)
public class CierreFacade {

    public static final String[] MANGUERAS_GASOHOL = {"1.1", "1.2", "2.1", "2.2"};
    public static final String[] MANGUERAS_DIESEL = {"1.1", "2.1"};

    private final CalculoService calculoService = new CalculoService();
    private final CierreTurnoDAO cierreDAO = new CierreTurnoDAO();

    // Formulario vacío con precios por defecto
    public CierreTurnoDTO nuevoCierre() {
        CierreTurnoDTO c = new CierreTurnoDTO();
        c.setFecha(LocalDate.now().toString());
        c.setTurno(CalculoService.TURNO_1);
        c.setPrecioGasohol(21.09);
        c.setPrecioDiesel(24.49);
        c.setPrecioGLP(48.00);
        for (String cod : MANGUERAS_GASOHOL) {
            c.getMangueras().add(new LecturaMangueraDTO(CierreTurnoDTO.GASOHOL, cod));
        }
        for (String cod : MANGUERAS_DIESEL) {
            c.getMangueras().add(new LecturaMangueraDTO(CierreTurnoDTO.DIESEL, cod));
        }
        return c;
    }

    public CierreTurnoDTO calcular(CierreTurnoDTO cierre) {
        calculoService.calcular(cierre);
        return cierre;
    }

    public int calcularYGuardar(CierreTurnoDTO cierre) throws SQLException {
        calculoService.calcular(cierre);
        return cierreDAO.insertar(cierre);
    }

    public boolean calcularYActualizar(CierreTurnoDTO cierre) throws SQLException {
        calculoService.calcular(cierre);
        return cierreDAO.actualizar(cierre);
    }

    public CierreTurnoDTO buscarPorId(int id) throws SQLException {
        CierreTurnoDTO c = cierreDAO.buscarPorId(id);
        if (c != null) {
            c.setReglasBono(calculoService.generarReglasBono(c));
        }
        return c;
    }

    public List<CierreTurnoDTO> listarHistorial(String fecha, String grifero) throws SQLException {
        return cierreDAO.listar(fecha, grifero);
    }

    public boolean eliminar(int id) throws SQLException {
        return cierreDAO.eliminar(id);
    }
}
