package pe.upeu.farmacia.controller;

import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import pe.upeu.farmacia.config.AppContext;
import pe.upeu.farmacia.model.Compra;
import pe.upeu.farmacia.service.CompraService;
import pe.upeu.farmacia.util.AlertUtil;

import java.time.LocalDate;

public class CompraController {

    @FXML private TableView<Compra> tabla;
    @FXML private TableColumn<Compra, Long> colId;
    @FXML private TableColumn<Compra, Long> colProveedorId;
    @FXML private TableColumn<Compra, String> colFecha;
    @FXML private TableColumn<Compra, Double> colTotal;
    @FXML private TextField txtBuscar;
    @FXML private TextField txtProveedorId;
    @FXML private DatePicker txtFecha;
    @FXML private TextField txtTotal;
    @FXML private Button btnGuardar;
    @FXML private Label lblModo;

    private final CompraService service = AppContext.getInstance().getCompraService();
    private final ObservableList<Compra> datos = FXCollections.observableArrayList();
    private Compra seleccionado;
    private boolean modoNuevo = true;

    @FXML
    private void initialize() {
        colId.setCellValueFactory(new PropertyValueFactory<>("id"));
        colProveedorId.setCellValueFactory(new PropertyValueFactory<>("proveedorId"));
        colFecha.setCellValueFactory(c -> new SimpleStringProperty(
                c.getValue().getFecha() != null ? c.getValue().getFecha().toString() : ""));
        colTotal.setCellValueFactory(new PropertyValueFactory<>("total"));

        tabla.setItems(datos);
        tabla.getSelectionModel().selectedItemProperty().addListener((obs, oldValue, nuevo) -> {
            seleccionado = nuevo;
            if (nuevo != null) {
                cargarFormulario(nuevo);
                modoNuevo = false;
                lblModo.setText("Editando compra #" + nuevo.getId());
                btnGuardar.setText("Actualizar");
            }
        });

        mostrarCompras();
        limpiarFormulario();
    }

    @FXML
    private void buscar() {
        String termino = txtBuscar.getText();
        if (termino == null || termino.isBlank()) {
            mostrarCompras();
            return;
        }
        String filtro = termino.toLowerCase();
        datos.setAll(service.listarTodos().stream()
                .filter(c -> String.valueOf(c.getProveedorId()).contains(filtro)
                        || c.getFecha().toString().contains(filtro)
                        || String.valueOf(c.getTotal()).contains(filtro))
                .toList());
    }

    @FXML
    private void guardar() {
        try {
            Compra compra = leerFormulario();
            if (modoNuevo) {
                service.agregar(compra);
                AlertUtil.info("Compra", "Compra registrada.");
            } else {
                service.actualizar(compra);
                AlertUtil.info("Compra", "Compra actualizada.");
            }
            mostrarCompras();
            limpiarFormulario();
        } catch (IllegalArgumentException e) {
            AlertUtil.error("Validacion", e.getMessage());
        }
    }

    @FXML
    private void eliminar() {
        if (seleccionado == null) {
            AlertUtil.error("Seleccion", "Seleccione una compra de la tabla.");
            return;
        }
        if (!AlertUtil.confirmar("Eliminar compra",
                "Eliminar compra #" + seleccionado.getId() + "?")) {
            return;
        }
        try {
            service.eliminar(seleccionado.getId());
            mostrarCompras();
            limpiarFormulario();
            AlertUtil.info("Compra", "Compra eliminada.");
        } catch (IllegalArgumentException e) {
            AlertUtil.error("Error", e.getMessage());
        }
    }

    @FXML
    private void limpiar() {
        limpiarFormulario();
    }

    private void mostrarCompras() {
        datos.setAll(service.listarTodos());
    }

    private Compra leerFormulario() {
        Compra c = new Compra();
        if (!modoNuevo && seleccionado != null) {
            c.setId(seleccionado.getId());
        }
        String proveedorIdText = txtProveedorId.getText().trim();
        if (!proveedorIdText.matches("\\d+")) {
            throw new IllegalArgumentException("El ID del proveedor debe ser un numero entero.");
        }
        c.setProveedorId(Long.parseLong(proveedorIdText));
        LocalDate fecha = txtFecha.getValue();
        if (fecha == null) {
            throw new IllegalArgumentException("La fecha es obligatoria.");
        }
        c.setFecha(fecha);
        try {
            c.setTotal(Double.parseDouble(txtTotal.getText().trim()));
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException("El total debe ser un numero valido.");
        }
        return c;
    }

    private void cargarFormulario(Compra c) {
        txtProveedorId.setText(String.valueOf(c.getProveedorId()));
        txtFecha.setValue(c.getFecha());
        txtTotal.setText(String.valueOf(c.getTotal()));
    }

    private void limpiarFormulario() {
        seleccionado = null;
        modoNuevo = true;
        tabla.getSelectionModel().clearSelection();
        txtBuscar.clear();
        txtProveedorId.clear();
        txtFecha.setValue(LocalDate.now());
        txtTotal.clear();
        lblModo.setText("Nueva compra");
        btnGuardar.setText("Guardar");
        txtProveedorId.requestFocus();
    }
}
