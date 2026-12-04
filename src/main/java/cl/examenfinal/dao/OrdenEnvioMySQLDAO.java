package cl.examenfinal.dao;

import cl.examenfinal.excepciones.PersistenciaException;
import cl.examenfinal.modelo.*;
import cl.examenfinal.util.ConexionBD;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class OrdenEnvioMySQLDAO implements OrdenEnvioDAO {

    @Override
    public List<OrdenEnvio> listar() {
        String sql = "SELECT o.codigo, o.descripcion, o.cantidad_envios, o.estado, o.tipo, "
                + "r.codigo AS rem_codigo, r.nombre, r.correo, "
                + "d.kilometro, d.prioridad, p.tamano, p.proteccion "
                + "FROM ORDEN_ENVIO o "
                + "JOIN REMITENTE r ON o.REMITENTE_codigo = r.codigo "
                + "LEFT JOIN ENVIO_DOCUMENTO d ON o.codigo = d.codigo "
                + "LEFT JOIN ENVIO_PAQUETE p ON o.codigo = p.codigo "
                + "ORDER BY o.codigo";
        List<OrdenEnvio> lista = new ArrayList<>();
        try (Connection con = ConexionBD.getConnection();
             PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                Remitente remitente = new Remitente(
                        rs.getString("rem_codigo"),
                        rs.getString("nombre"),
                        rs.getString("correo"));
                String tipo = rs.getString("tipo");
                OrdenEnvio orden;
                if (tipo.equals("DOCUMENTO")) {
                    orden = new EnvioDocumentos(
                            rs.getString("codigo"),
                            rs.getString("descripcion"),
                            rs.getInt("cantidad_envios"),
                            rs.getString("estado"),
                            remitente,
                            rs.getInt("kilometro"),
                            rs.getString("prioridad"));
                } else if (tipo.equals("PAQUETE")) {
                    orden = new EnvioPaquete(
                            rs.getString("codigo"),
                            rs.getString("descripcion"),
                            rs.getInt("cantidad_envios"),
                            rs.getString("estado"),
                            remitente,
                            rs.getString("tamano"),
                            rs.getString("proteccion"));
                } else {
                    throw new PersistenciaException("Tipo desconocido: " + tipo);
                }
                lista.add(orden);
            }
        } catch (SQLException e) {
            throw new PersistenciaException("Error al listar las órdenes", e);
        }
        return lista;
    }

    @Override
    public void guardar(OrdenEnvio orden) {
        String sqlOrden = "INSERT INTO ORDEN_ENVIO "
                + "(codigo, descripcion, cantidad_envios, estado, tipo, REMITENTE_codigo) "
                + "VALUES (?, ?, ?, ?, ?, ?)";
        try (Connection con = ConexionBD.getConnection();
             PreparedStatement ps = con.prepareStatement(sqlOrden)) {
            ps.setString(1, orden.getCodigo());
            ps.setString(2, orden.getDescripcion());
            ps.setInt(3, orden.getCantidad());
            ps.setString(4, orden.getEstado());
            ps.setString(5, orden.getTipo());
            ps.setString(6, orden.getRemitente().getCodigo());
            ps.executeUpdate();

            if (orden instanceof EnvioDocumentos) {
                EnvioDocumentos doc = (EnvioDocumentos) orden;
                String sqlDoc = "INSERT INTO ENVIO_DOCUMENTO (codigo, kilometro, prioridad) "
                        + "VALUES (?, ?, ?)";
                try (PreparedStatement psDoc = con.prepareStatement(sqlDoc)) {
                    psDoc.setString(1, doc.getCodigo());
                    psDoc.setInt(2, doc.getKilometros());
                    psDoc.setString(3, doc.getPrioridad());
                    psDoc.executeUpdate();
                }
            } else if (orden instanceof EnvioPaquete) {
                EnvioPaquete paq = (EnvioPaquete) orden;
                String sqlPaq = "INSERT INTO ENVIO_PAQUETE (codigo, tamano, proteccion) "
                        + "VALUES (?, ?, ?)";
                try (PreparedStatement psPaq = con.prepareStatement(sqlPaq)) {
                    psPaq.setString(1, paq.getCodigo());
                    psPaq.setString(2, paq.getTamano());
                    psPaq.setString(3, paq.getProteccion());
                    psPaq.executeUpdate();
                }
            } else {
                throw new PersistenciaException("Tipo desconocido: " + orden.getTipo());
            }
        } catch (SQLException e) {
            throw new PersistenciaException("Error al guardar la orden " + orden.getCodigo(), e);
        }
    }

    @Override
    public void actualizar(OrdenEnvio orden) {
        String sqlOrden = "UPDATE ORDEN_ENVIO SET descripcion = ?, cantidad_envios = ?, "
                + "estado = ?, REMITENTE_codigo = ? WHERE codigo = ?";
        try (Connection con = ConexionBD.getConnection();
             PreparedStatement ps = con.prepareStatement(sqlOrden)) {
            ps.setString(1, orden.getDescripcion());
            ps.setInt(2, orden.getCantidad());
            ps.setString(3, orden.getEstado());
            ps.setString(4, orden.getRemitente().getCodigo());
            ps.setString(5, orden.getCodigo());
            ps.executeUpdate();

            if (orden instanceof EnvioDocumentos) {
                EnvioDocumentos doc = (EnvioDocumentos) orden;
                String sqlDoc = "UPDATE ENVIO_DOCUMENTO SET kilometro = ?, prioridad = ? "
                        + "WHERE codigo = ?";
                try (PreparedStatement psDoc = con.prepareStatement(sqlDoc)) {
                    psDoc.setInt(1, doc.getKilometros());
                    psDoc.setString(2, doc.getPrioridad());
                    psDoc.setString(3, doc.getCodigo());
                    psDoc.executeUpdate();
                }
            } else if (orden instanceof EnvioPaquete) {
                EnvioPaquete paq = (EnvioPaquete) orden;
                String sqlPaq = "UPDATE ENVIO_PAQUETE SET tamano = ?, proteccion = ? "
                        + "WHERE codigo = ?";
                try (PreparedStatement psPaq = con.prepareStatement(sqlPaq)) {
                    psPaq.setString(1, paq.getTamano());
                    psPaq.setString(2, paq.getProteccion());
                    psPaq.setString(3, paq.getCodigo());
                    psPaq.executeUpdate();
                }
            } else {
                throw new PersistenciaException("Tipo desconocido: " + orden.getTipo());
            }
        } catch (SQLException e) {
            throw new PersistenciaException("Error al actualizar la orden " + orden.getCodigo(), e);
        }
    }

    @Override
    public void eliminar(String codigo) {
        try (Connection con = ConexionBD.getConnection();
             PreparedStatement psDoc = con.prepareStatement(
                     "DELETE FROM ENVIO_DOCUMENTO WHERE codigo = ?");
             PreparedStatement psPaq = con.prepareStatement(
                     "DELETE FROM ENVIO_PAQUETE WHERE codigo = ?");
             PreparedStatement psOrden = con.prepareStatement(
                     "DELETE FROM ORDEN_ENVIO WHERE codigo = ?")) {
            psDoc.setString(1, codigo);
            psDoc.executeUpdate();
            psPaq.setString(1, codigo);
            psPaq.executeUpdate();
            psOrden.setString(1, codigo);
            psOrden.executeUpdate();
        } catch (SQLException e) {
            throw new PersistenciaException("Error al eliminar la orden " + codigo, e);
        }
    }
}