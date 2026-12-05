package cl.examenfinal.controlador;
import cl.examenfinal.modelo.EnvioDocumentos;
import cl.examenfinal.modelo.EnvioPaquete;
import cl.examenfinal.dao.OrdenEnvioDAO;
import cl.examenfinal.dao.OrdenEnvioMySQLDAO;
import cl.examenfinal.excepciones.PersistenciaException;
import cl.examenfinal.modelo.OrdenEnvio;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.scene.control.*;

public class OrdenEnvioController {

    @FXML private TextField txtCodigo, txtDescripcion, txtCantidad, txtRemitente, txtKilometros;
    @FXML private ComboBox<String> cbEstado, cbTipo, cbPrioridad, cbTamano, cbProteccion;
    @FXML private TableView<OrdenEnvio> tablaOrdenes;
    @FXML private TableColumn<OrdenEnvio, String> colCodigo, colTipo, colDescripcion,
            colCantidad, colEstado, colRemitente, colDetalle, colValor;

    private OrdenEnvioDAO dao = new OrdenEnvioMySQLDAO();

    @FXML
    public void initialize() {
        cbEstado.getItems().addAll("Pendiente", "En proceso", "Finalizada");
        cbTipo.getItems().addAll("DOCUMENTO", "PAQUETE");
        cbPrioridad.getItems().addAll("NORMAL", "URGENTE");
        cbTamano.getItems().addAll("PEQUENO", "MEDIANO");
        cbProteccion.getItems().addAll("SIMPLE", "REFORZADA");

        colCodigo.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getCodigo()));
        colTipo.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getTipo()));
        colDescripcion.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getDescripcion()));
        colCantidad.setCellValueFactory(c -> new SimpleStringProperty(String.valueOf(c.getValue().getCantidad())));
        colEstado.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getEstado()));
        colRemitente.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getRemitente().getNombre()));
        colDetalle.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getDetalle()));
        colValor.setCellValueFactory(c -> new SimpleStringProperty(String.valueOf(c.getValue().calcularValor())));

        cargarTabla();
        tablaOrdenes.getSelectionModel().selectedItemProperty().addListener(
                (obs, anterior, orden) -> {
                    if (orden != null) {
                        mostrarEnFormulario(orden);
                    }
                });
    }

    private void cargarTabla() {
        try {
            tablaOrdenes.setItems(FXCollections.observableArrayList(dao.listar()));
        } catch (PersistenciaException e) {
            mostrarAlerta(Alert.AlertType.ERROR, e.getMessage());
        }
    }
    private void mostrarEnFormulario(OrdenEnvio orden) {
        txtCodigo.setText(orden.getCodigo());
        txtDescripcion.setText(orden.getDescripcion());
        txtCantidad.setText(String.valueOf(orden.getCantidad()));
        cbEstado.setValue(orden.getEstado());
        txtRemitente.setText(orden.getRemitente().getCodigo());
        cbTipo.setValue(orden.getTipo());

        if (orden instanceof EnvioDocumentos) {
            EnvioDocumentos doc = (EnvioDocumentos) orden;
            txtKilometros.setText(String.valueOf(doc.getKilometros()));
            cbPrioridad.setValue(doc.getPrioridad());
            cbTamano.setValue(null);
            cbProteccion.setValue(null);
        } else if (orden instanceof EnvioPaquete) {
            EnvioPaquete paq = (EnvioPaquete) orden;
            cbTamano.setValue(paq.getTamano());
            cbProteccion.setValue(paq.getProteccion());
            txtKilometros.clear();
            cbPrioridad.setValue(null);
        }
    }

    @FXML
    private void limpiar() {
        txtCodigo.clear();
        txtDescripcion.clear();
        txtCantidad.clear();
        txtRemitente.clear();
        txtKilometros.clear();
        cbEstado.setValue(null);
        cbTipo.setValue(null);
        cbPrioridad.setValue(null);
        cbTamano.setValue(null);
        cbProteccion.setValue(null);
        tablaOrdenes.getSelectionModel().clearSelection();
    }
    private void mostrarAlerta(Alert.AlertType tipo, String mensaje) {
        Alert alerta = new Alert(tipo);
        alerta.setHeaderText(null);
        alerta.setContentText(mensaje);
        alerta.showAndWait();
    }
}