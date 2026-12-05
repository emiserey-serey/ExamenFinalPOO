package cl.examenfinal.controlador;
import cl.examenfinal.repositorio.OrdenEnvioRepository;
import cl.examenfinal.modelo.Remitente;
import cl.examenfinal.modelo.EnvioDocumentos;
import cl.examenfinal.modelo.EnvioPaquete;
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

    private OrdenEnvioRepository repositorio = new OrdenEnvioRepository();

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
            tablaOrdenes.setItems(FXCollections.observableArrayList(repositorio.listar()));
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
    private OrdenEnvio leerFormulario() {
        String codigo = txtCodigo.getText().trim();
        String descripcion = txtDescripcion.getText().trim();
        String textoCantidad = txtCantidad.getText().trim();
        String codRemitente = txtRemitente.getText().trim();
        String estado = cbEstado.getValue();
        String tipo = cbTipo.getValue();

        if (codigo.isEmpty() || descripcion.isEmpty() || textoCantidad.isEmpty()
                || codRemitente.isEmpty() || estado == null || tipo == null) {
            throw new IllegalArgumentException("Complete todos los campos obligatorios.");
        }
        if (codigo.length() != 8 || !codigo.startsWith("ENV-")) {
            throw new IllegalArgumentException("El código debe tener formato ENV-0000.");
        }
        if (codRemitente.length() != 8 || !codRemitente.startsWith("ENT-")) {
            throw new IllegalArgumentException("El remitente debe tener formato ENT-0000.");
        }
        int cantidad = Integer.parseInt(textoCantidad);
        if (cantidad < 1 || cantidad > 100) {
            throw new IllegalArgumentException("La cantidad debe estar entre 1 y 100.");
        }

        Remitente remitente = new Remitente(codRemitente, "", "");

        if (tipo.equals("DOCUMENTO")) {
            String textoKm = txtKilometros.getText().trim();
            String prioridad = cbPrioridad.getValue();
            if (textoKm.isEmpty() || prioridad == null) {
                throw new IllegalArgumentException("Ingrese kilómetros y prioridad.");
            }
            int kilometros = Integer.parseInt(textoKm);
            if (kilometros < 1 || kilometros > 500) {
                throw new IllegalArgumentException("Los kilómetros deben estar entre 1 y 500.");
            }
            return new EnvioDocumentos(codigo, descripcion, cantidad, estado, remitente,
                    kilometros, prioridad);
        } else {
            String tamano = cbTamano.getValue();
            String proteccion = cbProteccion.getValue();
            if (tamano == null || proteccion == null) {
                throw new IllegalArgumentException("Seleccione tamaño y protección.");
            }
            return new EnvioPaquete(codigo, descripcion, cantidad, estado, remitente,
                    tamano, proteccion);
        }
    }

    @FXML
    private void guardar() {
        try {
            OrdenEnvio orden = leerFormulario();
            repositorio.guardar(orden);
            mostrarAlerta(Alert.AlertType.INFORMATION, "Orden guardada correctamente.");
            cargarTabla();
            limpiar();
        } catch (NumberFormatException e) {
            mostrarAlerta(Alert.AlertType.WARNING, "Cantidad y kilómetros deben ser números.");
        } catch (IllegalArgumentException e) {
            mostrarAlerta(Alert.AlertType.WARNING, e.getMessage());
        } catch (PersistenciaException e) {
            mostrarAlerta(Alert.AlertType.ERROR, e.getMessage());
        }
    }
    @FXML
    private void actualizar() {
        OrdenEnvio seleccionada = tablaOrdenes.getSelectionModel().getSelectedItem();
        if (seleccionada == null) {
            mostrarAlerta(Alert.AlertType.WARNING, "Seleccione una orden de la tabla.");
            return;
        }
        try {
            OrdenEnvio orden = leerFormulario();
            if (!orden.getCodigo().equals(seleccionada.getCodigo())) {
                throw new IllegalArgumentException("No se puede cambiar el código de la orden.");
            }
            if (!orden.getTipo().equals(seleccionada.getTipo())) {
                throw new IllegalArgumentException("No se puede cambiar el tipo de la orden.");
            }
            repositorio.actualizar(orden);
            mostrarAlerta(Alert.AlertType.INFORMATION, "Orden actualizada correctamente.");
            cargarTabla();
            limpiar();
        } catch (NumberFormatException e) {
            mostrarAlerta(Alert.AlertType.WARNING, "Cantidad y kilómetros deben ser números.");
        } catch (IllegalArgumentException e) {
            mostrarAlerta(Alert.AlertType.WARNING, e.getMessage());
        } catch (PersistenciaException e) {
            mostrarAlerta(Alert.AlertType.ERROR, e.getMessage());
        }
    }

    @FXML
    private void eliminar() {
        OrdenEnvio seleccionada = tablaOrdenes.getSelectionModel().getSelectedItem();
        if (seleccionada == null) {
            mostrarAlerta(Alert.AlertType.WARNING, "Seleccione una orden de la tabla.");
            return;
        }
        Alert confirmacion = new Alert(Alert.AlertType.CONFIRMATION);
        confirmacion.setHeaderText(null);
        confirmacion.setContentText("¿Eliminar la orden " + seleccionada.getCodigo() + "?");
        if (confirmacion.showAndWait().get() == ButtonType.OK) {
            try {
                repositorio.eliminar(seleccionada.getCodigo());
                mostrarAlerta(Alert.AlertType.INFORMATION, "Orden eliminada correctamente.");
                cargarTabla();
                limpiar();
            } catch (PersistenciaException e) {
                mostrarAlerta(Alert.AlertType.ERROR, e.getMessage());
            }
        }
    }

    private void mostrarAlerta(Alert.AlertType tipo, String mensaje) {
        Alert alerta = new Alert(tipo);
        alerta.setHeaderText(null);
        alerta.setContentText(mensaje);
        alerta.showAndWait();
    }
}