package pe.upeu.farmacia.controller;

import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import pe.upeu.farmacia.config.AppContext;
import pe.upeu.farmacia.model.Cliente;
import pe.upeu.farmacia.service.ClienteService;
import pe.upeu.farmacia.util.AlertUtil;

public class ClienteController {

    @FXML private TableView<Cliente> tabla;
    @FXML private TableColumn<Cliente, Long> colId;
    @FXML private TableColumn<Cliente, String> colDni;
    @FXML private TableColumn<Cliente, String> colNombre;
    @FXML private TableColumn<Cliente, String> colApellido;
    @FXML private TableColumn<Cliente, String> colTelefono;
    @FXML private TableColumn<Cliente, String> colDireccion;
    @FXML private TextField txtBuscar;
    @FXML private TextField txtDni;
    @FXML private TextField txtNombre;
    @FXML private TextField txtApellido;
    @FXML private TextField txtTelefono;
    @FXML private TextField txtDireccion;
    @FXML private Button btnAgregar;
    @FXML private Label lblModo;

    private final ClienteService service = AppContext.getInstance().getClienteService();
    private final ObservableList<Cliente> datos = FXCollections.observableArrayList();
    private Cliente seleccionado;
    private boolean modoNuevo;

    @FXML
    private void initialize() {
        colId.setCellValueFactory(new PropertyValueFactory<>("id"));
        colDni.setCellValueFactory(new PropertyValueFactory<>("dni"));
        colNombre.setCellValueFactory(new PropertyValueFactory<>("nombre"));
        colApellido.setCellValueFactory(new PropertyValueFactory<>("apellido"));
        colTelefono.setCellValueFactory(c -> new SimpleStringProperty(
                valorSeguro(c.getValue().getTelefono())));
        colDireccion.setCellValueFactory(c -> new SimpleStringProperty(
                valorSeguro(c.getValue().getDireccion())));

        tabla.setItems(datos);
        tabla.getSelectionModel().selectedItemProperty().addListener((obs, oldVal, nuevo) -> {
            seleccionado = nuevo;
            if (nuevo != null) {
                cargarFormulario(nuevo);
                modoNuevo = false;
                lblModo.setText("Editando cliente #" + nuevo.getId());
                btnAgregar.setText("Actualizar");
            }
        });

        mostrarClientes();
        limpiarFormulario();
    }

    @FXML
    private void buscar() {
        datos.setAll(service.buscar(txtBuscar.getText()));
    }

    @FXML
    private void agregar() {
        try {
            Cliente c = leerFormulario();
            if (modoNuevo) {
                service.agregar(c);
                AlertUtil.info("Exito", "Cliente registrado correctamente.");
            } else {
                service.actualizar(c);
                AlertUtil.info("Exito", "Cliente actualizado correctamente.");
            }
            mostrarClientes();
            limpiarFormulario();
        } catch (IllegalArgumentException e) {
            AlertUtil.error("Validacion", e.getMessage());
        }
    }

    @FXML
    private void eliminar() {
        if (seleccionado == null) {
            AlertUtil.error("Seleccion", "Seleccione un cliente de la tabla.");
            return;
        }
        if (!AlertUtil.confirmar("Eliminar",
                "Eliminar a " + seleccionado.getNombreCompleto() + " (DNI: " + seleccionado.getDni() + ")?")) {
            return;
        }
        try {
            service.eliminar(seleccionado.getId());
            AlertUtil.info("Exito", "Cliente eliminado.");
            mostrarClientes();
            limpiarFormulario();
        } catch (IllegalArgumentException e) {
            AlertUtil.error("Error", e.getMessage());
        }
    }

    @FXML
    private void limpiar() {
        limpiarFormulario();
    }

    private void mostrarClientes() {
        datos.setAll(service.listarTodos());
    }

    private Cliente leerFormulario() {
        Cliente c = new Cliente();
        if (!modoNuevo && seleccionado != null) {
            c.setId(seleccionado.getId());
        }
        c.setDni(txtDni.getText().trim());
        c.setNombre(txtNombre.getText().trim());
        c.setApellido(txtApellido.getText().trim());
        c.setTelefono(txtTelefono.getText().trim());
        c.setDireccion(txtDireccion.getText().trim());
        return c;
    }

    private void cargarFormulario(Cliente c) {
        txtDni.setText(c.getDni());
        txtNombre.setText(c.getNombre());
        txtApellido.setText(c.getApellido());
        txtTelefono.setText(c.getTelefono());
        txtDireccion.setText(c.getDireccion());
    }

    private void limpiarFormulario() {
        seleccionado = null;
        modoNuevo = true;
        tabla.getSelectionModel().clearSelection();
        txtDni.clear();
        txtNombre.clear();
        txtApellido.clear();
        txtTelefono.clear();
        txtDireccion.clear();
        txtBuscar.clear();
        lblModo.setText("Nuevo cliente");
        btnAgregar.setText("Agregar");
        txtDni.requestFocus();
    }

    private static String valorSeguro(String valor) {
        return valor != null ? valor : "";
    }
}
