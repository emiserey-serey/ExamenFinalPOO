package cl.examenfinal.dao;

import cl.examenfinal.modelo.OrdenEnvio;

import java.util.List;

public interface OrdenEnvioDAO {
    List<OrdenEnvio> listar();

    void guardar(OrdenEnvio orden);

    void actualizar(OrdenEnvio orden);

    void eliminar(String codigo);
}