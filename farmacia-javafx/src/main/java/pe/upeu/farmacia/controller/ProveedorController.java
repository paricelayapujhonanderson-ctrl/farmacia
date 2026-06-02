package pe.upeu.farmacia.controller;

import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import pe.upeu.farmacia.config.AppContext;
import pe.upeu.farmacia.model.Proveedor;
import pe.upeu.farmacia.service.ProveedorService;
import pe.upeu.farmacia.util.AlertUtil;

public class ProveedorController {

    @FXML private TableView<Proveedor> tabla;
    @FXML private TableColumn<Proveedor, Long> colId;
    @FXML private TableColumn<Proveedor, String> colRazonSocial;
    @FXML private TableColumn<Proveedor, String> colRuc;
    @FXML private TableColumn<Proveedor, String> colTelefono;
    @FXML private TableColumn<Proveedor, String> colEmail;
    @FXML private TableColumn<Proveedor, String> colDireccion;
    @FXML private TextField txtBuscar;
    @FXML private TextField txtRazonSocial;
    @FXML private TextField txtRuc;
    @FXML private TextField txtTelefono;
    @FXML private TextField txtEmail;
    @FXML private TextField txtDireccion;
    @FXML private Button btnGuardar;
    @FXML private Label lblModo;

    private final ProveedorService service = AppContext.getInstance().getProveedorService();
    private final ObservableList<Proveedor> datos = FXCollections.observableArrayList();
    private Proveedor seleccionado;
    private boolean modoNuevo = true;

    @FXML
    private void initialize() {
        colId.setCellValueFactory(new PropertyValueFactory<>("id"));
        colRazonSocial.setCellValueFactory(new PropertyValueFactory<>("razonSocial"));
        colRuc.setCellValueFactory(new PropertyValueFactory<>("ruc"));
        colTelefono.setCellValueFactory(new PropertyValueFactory<>("telefono"));
        colEmail.setCellValueFactory(new PropertyValueFactory<>("email"));
        colDireccion.setCellValueFactory(c -> new SimpleStringProperty(valorSeguro(c.getValue().getDireccion())));

        tabla.setItems(datos);
        tabla.getSelectionModel().selectedItemProperty().addListener((obs, oldValue, nuevo) -> {
            seleccionado = nuevo;
            if (nuevo != null) {
                cargarFormulario(nuevo);
                modoNuevo = false;
                lblModo.setText("Editando proveedor #" + nuevo.getId());
                btnGuardar.setText("Actualizar");
            }
        });

        mostrarProveedores();
        limpiarFormulario();
    }

    @FXML
    private void buscar() {
        String termino = txtBuscar.getText();
        if (termino == null || termino.isBlank()) {
            mostrarProveedores();
        } else {
            // Buscar localmente por razon social, ruc o telefono
            String filtro = termino.toLowerCase();
            datos.setAll(service.listarTodos().stream()
                    .filter(p -> p.getRazonSocial().toLowerCase().contains(filtro)
                            || p.getRuc().toLowerCase().contains(filtro)
                            || p.getTelefono().toLowerCase().contains(filtro))
                    .toList());
        }
    }

    @FXML
    private void guardar() {
        try {
            Proveedor proveedor = leerFormulario();
            if (modoNuevo) {
                service.agregar(proveedor);
                AlertUtil.info("Proveedor", "Proveedor registrado.");
            } else {
                service.actualizar(proveedor);
                AlertUtil.info("Proveedor", "Proveedor actualizado.");
            }
            mostrarProveedores();
            limpiarFormulario();
        } catch (IllegalArgumentException e) {
            AlertUtil.error("Validacion", e.getMessage());
        }
    }

    @FXML
    private void eliminar() {
        if (seleccionado == null) {
            AlertUtil.error("Seleccion", "Seleccione un proveedor de la tabla.");
            return;
        }
        if (!AlertUtil.confirmar("Eliminar proveedor",
                "Eliminar a " + seleccionado.getRazonSocial() + " (RUC: " + seleccionado.getRuc() + ")?")) {
            return;
        }
        try {
            service.eliminar(seleccionado.getId());
            mostrarProveedores();
            limpiarFormulario();
            AlertUtil.info("Proveedor", "Proveedor eliminado.");
        } catch (IllegalArgumentException e) {
            AlertUtil.error("Error", e.getMessage());
        }
    }

    @FXML
    private void limpiar() {
        limpiarFormulario();
    }

    private void mostrarProveedores() {
        datos.setAll(service.listarTodos());
    }

    private Proveedor leerFormulario() {
        Proveedor p = new Proveedor();
        if (!modoNuevo && seleccionado != null) {
            p.setId(seleccionado.getId());
        }
        p.setRazonSocial(txtRazonSocial.getText().trim());
        p.setRuc(txtRuc.getText().trim());
        p.setTelefono(txtTelefono.getText().trim());
        p.setEmail(txtEmail.getText().trim());
        p.setDireccion(txtDireccion.getText().trim());
        return p;
    }

    private void cargarFormulario(Proveedor p) {
        txtRazonSocial.setText(p.getRazonSocial());
        txtRuc.setText(p.getRuc());
        txtTelefono.setText(p.getTelefono());
        txtEmail.setText(p.getEmail());
        txtDireccion.setText(p.getDireccion());
    }

    private void limpiarFormulario() {
        seleccionado = null;
        modoNuevo = true;
        tabla.getSelectionModel().clearSelection();
        txtBuscar.clear();
        txtRazonSocial.clear();
        txtRuc.clear();
        txtTelefono.clear();
        txtEmail.clear();
        txtDireccion.clear();
        lblModo.setText("Nuevo proveedor");
        btnGuardar.setText("Guardar");
        txtRazonSocial.requestFocus();
    }

    private static String valorSeguro(String valor) {
        return valor != null ? valor : "";
    }
}
