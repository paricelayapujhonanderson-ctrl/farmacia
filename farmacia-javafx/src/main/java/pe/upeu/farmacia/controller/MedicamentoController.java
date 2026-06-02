package pe.upeu.farmacia.controller;

import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import pe.upeu.farmacia.config.AppContext;
import pe.upeu.farmacia.model.Medicamento;
import pe.upeu.farmacia.service.MedicamentoService;

public class MedicamentoController {

    @FXML private TextField txtNombre;
    @FXML private TextField txtCategoria;
    @FXML private TextField txtMarca;
    @FXML private TextField txtPrecioCompra;
    @FXML private TextField txtPrecioVenta;
    @FXML private TextField txtStock;
    @FXML private TextField txtFechaVencimiento;
    @FXML private TextField txtBuscar;

    @FXML private TableView<Medicamento> tblDatos;
    @FXML private TableColumn<Medicamento, Long> colId;
    @FXML private TableColumn<Medicamento, String> colNombre;
    @FXML private TableColumn<Medicamento, String> colCategoria;
    @FXML private TableColumn<Medicamento, String> colMarca;
    @FXML private TableColumn<Medicamento, Double> colPrecioCompra;
    @FXML private TableColumn<Medicamento, Double> colPrecioVenta;
    @FXML private TableColumn<Medicamento, Integer> colStock;
    @FXML private TableColumn<Medicamento, String> colFechaVencimiento;

    @FXML private Button btnAgregar;
    @FXML private Button btnEditar;
    @FXML private Button btnEliminar;
    @FXML private Button btnBuscar;
    @FXML private Button btnLimpiar;

    private static final String DEFAULT_TEXT_FIELD_STYLE =
            "-fx-background-radius: 5;"
            + "-fx-border-color: #dee2e6;"
            + "-fx-border-radius: 5;"
            + "-fx-padding: 8;";
    private static final String ERROR_TEXT_FIELD_STYLE =
            DEFAULT_TEXT_FIELD_STYLE
            + "-fx-border-color: red;"
            + "-fx-border-width: 2;";

    private final ObservableList<Medicamento> datos =
            FXCollections.observableArrayList();
    private final MedicamentoService service =
            AppContext.getInstance().getMedicamentoService();
    private Long idSeleccionado = null;

    @FXML
    public void initialize() {
        colId.setCellValueFactory(
                new PropertyValueFactory<>("id"));
        colNombre.setCellValueFactory(
                new PropertyValueFactory<>("nombre"));
        colCategoria.setCellValueFactory(
                new PropertyValueFactory<>("categoria"));
        colMarca.setCellValueFactory(
                new PropertyValueFactory<>("marca"));
        colPrecioCompra.setCellValueFactory(
                new PropertyValueFactory<>("precioCompra"));
        colPrecioVenta.setCellValueFactory(
                new PropertyValueFactory<>("precioVenta"));
        colStock.setCellValueFactory(
                new PropertyValueFactory<>("stock"));
        colFechaVencimiento.setCellValueFactory(
                new PropertyValueFactory<>("fechaVencimiento"));

        tblDatos.setItems(datos);
        mostrarTodos();

        tblDatos.getSelectionModel()
                .selectedItemProperty()
                .addListener((obs, old, seleccionado) -> {
                    if (seleccionado != null) {
                        idSeleccionado = seleccionado.getId();
                        txtNombre.setText(
                                seleccionado.getNombre());
                        txtCategoria.setText(
                                seleccionado.getCategoria());
                        txtMarca.setText(
                                seleccionado.getMarca());
                        txtPrecioCompra.setText(String.valueOf(
                                seleccionado.getPrecioCompra()));
                        txtPrecioVenta.setText(String.valueOf(
                                seleccionado.getPrecioVenta()));
                        txtStock.setText(String.valueOf(
                                seleccionado.getStock()));
                        txtFechaVencimiento.setText(
                                seleccionado.getFechaVencimiento());
                    }
                });
    }

    @FXML
    public void btnAgregar() {
        try {
            if (!validarFormulario()) {
                return;
            }
            Medicamento m = leerFormulario();
            service.guardar(m);
            mostrarAlerta("Exito",
                    "Medicamento registrado correctamente",
                    Alert.AlertType.INFORMATION);
            mostrarTodos();
            btnLimpiar();
        } catch (IllegalArgumentException e) {
            mostrarAlerta("Validacion",
                    e.getMessage(), Alert.AlertType.ERROR);
        }
    }

    @FXML
    public void btnEditar() {
        try {
            if (idSeleccionado == null) {
                mostrarAlerta("Error",
                        "Seleccione un medicamento de la tabla",
                        Alert.AlertType.ERROR);
                return;
            }
            if (!validarFormulario()) {
                return;
            }
            Medicamento m = leerFormulario();
            m.setId(idSeleccionado);
            service.actualizar(m);
            mostrarAlerta("Exito",
                    "Medicamento actualizado correctamente",
                    Alert.AlertType.INFORMATION);
            mostrarTodos();
            btnLimpiar();
        } catch (IllegalArgumentException e) {
            mostrarAlerta("Validacion",
                    e.getMessage(), Alert.AlertType.ERROR);
        }
    }

    @FXML
    public void btnEliminar() {
        if (idSeleccionado == null) {
            mostrarAlerta("Error",
                    "Seleccione un medicamento de la tabla",
                    Alert.AlertType.ERROR);
            return;
        }
        Alert confirm = new Alert(
                Alert.AlertType.CONFIRMATION);
        confirm.setTitle("Confirmar");
        confirm.setContentText(
                "¿Desea eliminar este medicamento?");
        if (confirm.showAndWait().orElse(
                ButtonType.CANCEL) == ButtonType.OK) {
            service.eliminar(idSeleccionado);
            mostrarAlerta("Exito",
                    "Medicamento eliminado correctamente",
                    Alert.AlertType.INFORMATION);
            mostrarTodos();
            btnLimpiar();
        }
    }

    @FXML
    public void btnBuscar() {
        String texto = txtBuscar.getText().trim();
        datos.clear();
        datos.addAll(service.buscar(texto));
    }

    @FXML
    public void btnLimpiar() {
        txtNombre.clear();
        txtCategoria.clear();
        txtMarca.clear();
        txtPrecioCompra.clear();
        txtPrecioVenta.clear();
        txtStock.clear();
        txtFechaVencimiento.clear();
        txtBuscar.clear();
        idSeleccionado = null;
        tblDatos.getSelectionModel().clearSelection();
        aplicarEstiloPredeterminado();
    }

    private void mostrarTodos() {
        datos.clear();
        datos.addAll(service.listarTodos());
    }

    private Medicamento leerFormulario() {
        Medicamento m = new Medicamento();
        m.setNombre(txtNombre.getText().trim());
        m.setCategoria(txtCategoria.getText().trim());
        m.setMarca(txtMarca.getText().trim());
        m.setPrecioCompra(Double.parseDouble(
                txtPrecioCompra.getText().trim()));
        m.setPrecioVenta(Double.parseDouble(
                txtPrecioVenta.getText().trim()));
        m.setStock(Integer.parseInt(
                txtStock.getText().trim()));
        m.setFechaVencimiento(
                txtFechaVencimiento.getText().trim());
        return m;
    }

    private boolean camposVacios() {
        return txtNombre.getText().trim().isEmpty()
                || txtCategoria.getText().trim().isEmpty()
                || txtMarca.getText().trim().isEmpty()
                || txtPrecioCompra.getText().trim().isEmpty()
                || txtPrecioVenta.getText().trim().isEmpty()
                || txtStock.getText().trim().isEmpty()
                || txtFechaVencimiento.getText().trim().isEmpty();
    }

    private boolean validarFormulario() {
        aplicarEstiloPredeterminado();
        boolean valido = true;

        if (txtNombre.getText().trim().isEmpty()) {
            marcarError(txtNombre);
            valido = false;
        }
        if (txtCategoria.getText().trim().isEmpty()) {
            marcarError(txtCategoria);
            valido = false;
        }
        if (txtMarca.getText().trim().isEmpty()) {
            marcarError(txtMarca);
            valido = false;
        }
        if (txtPrecioCompra.getText().trim().isEmpty()) {
            marcarError(txtPrecioCompra);
            valido = false;
        }
        if (txtPrecioVenta.getText().trim().isEmpty()) {
            marcarError(txtPrecioVenta);
            valido = false;
        }
        if (txtStock.getText().trim().isEmpty()) {
            marcarError(txtStock);
            valido = false;
        }
        if (txtFechaVencimiento.getText().trim().isEmpty()) {
            marcarError(txtFechaVencimiento);
            valido = false;
        }

        if (!valido) {
            mostrarAlerta("Datos incompletos",
                    "Complete los campos marcados en rojo.",
                    Alert.AlertType.ERROR);
            return false;
        }
        return validarNumeros();
    }

    private boolean validarNumeros() {
        try {
            Double.parseDouble(txtPrecioCompra.getText().trim());
        } catch (NumberFormatException e) {
            marcarError(txtPrecioCompra);
            mostrarAlerta("Precio inválido",
                    "Ingrese un número válido en Precio Compra.",
                    Alert.AlertType.ERROR);
            return false;
        }
        try {
            Double.parseDouble(txtPrecioVenta.getText().trim());
        } catch (NumberFormatException e) {
            marcarError(txtPrecioVenta);
            mostrarAlerta("Precio inválido",
                    "Ingrese un número válido en Precio Venta.",
                    Alert.AlertType.ERROR);
            return false;
        }
        try {
            Integer.parseInt(txtStock.getText().trim());
        } catch (NumberFormatException e) {
            marcarError(txtStock);
            mostrarAlerta("Stock inválido",
                    "Ingrese un número entero válido en Stock.",
                    Alert.AlertType.ERROR);
            return false;
        }
        return true;
    }

    private void aplicarEstiloPredeterminado() {
        txtNombre.setStyle(DEFAULT_TEXT_FIELD_STYLE);
        txtCategoria.setStyle(DEFAULT_TEXT_FIELD_STYLE);
        txtMarca.setStyle(DEFAULT_TEXT_FIELD_STYLE);
        txtPrecioCompra.setStyle(DEFAULT_TEXT_FIELD_STYLE);
        txtPrecioVenta.setStyle(DEFAULT_TEXT_FIELD_STYLE);
        txtStock.setStyle(DEFAULT_TEXT_FIELD_STYLE);
        txtFechaVencimiento.setStyle(DEFAULT_TEXT_FIELD_STYLE);
    }

    private void marcarError(TextField field) {
        field.setStyle(ERROR_TEXT_FIELD_STYLE);
    }

    private void mostrarAlerta(String titulo,
                               String mensaje, Alert.AlertType tipo) {
        Alert alert = new Alert(tipo);
        alert.setTitle(titulo);
        alert.setHeaderText(null);
        alert.setContentText(mensaje);
        alert.showAndWait();
    }
}