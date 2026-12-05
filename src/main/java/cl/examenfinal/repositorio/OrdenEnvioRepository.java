package cl.examenfinal.repositorio;

import cl.examenfinal.dao.OrdenEnvioDAO;
import cl.examenfinal.dao.OrdenEnvioMySQLDAO;
import cl.examenfinal.modelo.OrdenEnvio;
import java.util.List;

public class OrdenEnvioRepository {

    private static final int MAX_DOCUMENTOS = 10;
    private static final int MAX_PAQUETES = 8;

    private OrdenEnvioDAO dao = new OrdenEnvioMySQLDAO();

    public List<OrdenEnvio> listar() {
        return dao.listar();
    }

    public void guardar(OrdenEnvio orden) {
        validarR3(orden);
        dao.guardar(orden);
    }

    public void actualizar(OrdenEnvio orden) {
        validarR3(orden);
        dao.actualizar(orden);
    }

    public void eliminar(String codigo) {
        dao.eliminar(codigo);
    }

    private void validarR3(OrdenEnvio nueva) {
        if (nueva.getEstado().equals("Finalizada")) {
            return;
        }
        int activas = 0;
        for (OrdenEnvio o : dao.listar()) {
            if (o.getTipo().equals(nueva.getTipo())
                    && !o.getEstado().equals("Finalizada")
                    && !o.getCodigo().equals(nueva.getCodigo())) {
                activas++;
            }
        }
        int maximo;
        if (nueva.getTipo().equals("DOCUMENTO")) {
            maximo = MAX_DOCUMENTOS;
        } else {
            maximo = MAX_PAQUETES;
        }
        if (activas >= maximo) {
            throw new IllegalArgumentException("Regla R3: ya hay " + maximo
                    + " órdenes activas de tipo " + nueva.getTipo() + ".");
        }
    }
}