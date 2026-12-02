package com.utp.facade;

import com.utp.dao.GriferoDAO;
import com.utp.dto.GriferoDTO;
import com.utp.dto.ReniecResultadoDTO;
import com.utp.service.ReniecService;

import java.sql.SQLException;
import java.util.List;

// Façade del módulo de Gríferos: coordina el DAO local y el consumo de la API REST de RENIEC
public class GriferoFacade {

    private final GriferoDAO griferoDAO = new GriferoDAO();
    private final ReniecService reniecService = new ReniecService();

    public List<GriferoDTO> listar() throws SQLException {
        return griferoDAO.listar();
    }

    public GriferoDTO buscarPorDni(String dni) throws SQLException {
        return griferoDAO.buscarPorDni(dni);
    }

    public int registrar(GriferoDTO g) throws SQLException {
        return griferoDAO.insertar(g);
    }

    public boolean actualizar(GriferoDTO g) throws SQLException {
        return griferoDAO.actualizar(g);
    }

    public boolean eliminar(int id) throws SQLException {
        return griferoDAO.eliminar(id);
    }

    public ReniecResultadoDTO consultarReniec(String dni) {
        return reniecService.consultarPorDni(dni);
    }
}
