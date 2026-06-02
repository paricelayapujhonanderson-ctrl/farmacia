package pe.upeu.farmacia.controller;

import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.control.TextArea;
import pe.upeu.farmacia.config.AppContext;
import pe.upeu.farmacia.model.Venta;
import pe.upeu.farmacia.service.VentaService;
import pe.upeu.farmacia.util.AlertUtil;

import java.time.LocalDate;

public class VentaController {

    @FXML private TableView<Venta> tabla;
    @FXML private TableColumn<Venta, Long> colId;
    @FXML private TableColumn<Venta, Long> colClienteId;
    @FXML private TableColumn<Venta, String> colFecha;
    @FXML private TableColumn<Venta, Double> colTotal;
    @FXML private TextField txtBuscar;
    @FXML private TextField txtClienteId;
    @FXML private DatePicker txtFecha;
    @FXML private TextField txtTotal;
    @FXML private Button btnGuardar;
    @FXML private Label lblModo;

    private final VentaService service = AppContext.getInstance().getVentaService();
    private final ObservableList<Venta> datos = FXCollections.observableArrayList();
    private Venta seleccionado;
    private boolean modoNuevo = true;

    @FXML
    private void initialize() {
        colId.setCellValueFactory(new PropertyValueFactory<>("id"));
        colClienteId.setCellValueFactory(new PropertyValueFactory<>("clienteId"));
        colFecha.setCellValueFactory(c -> new SimpleStringProperty(
                c.getValue().getFecha() != null ? c.getValue().getFecha().toString() : ""));
        colTotal.setCellValueFactory(new PropertyValueFactory<>("total"));

        tabla.setItems(datos);
        tabla.getSelectionModel().selectedItemProperty().addListener((obs, oldValue, nuevo) -> {
            seleccionado = nuevo;
            if (nuevo != null) {
                cargarFormulario(nuevo);
                modoNuevo = false;
                lblModo.setText("Editando venta #" + nuevo.getId());
                btnGuardar.setText("Actualizar");
            }
        });

        mostrarVentas();
        limpiarFormulario();
    }

    @FXML
    private void buscar() {
        String termino = txtBuscar.getText();
        if (termino == null || termino.isBlank()) {
            mostrarVentas();
            return;
        }
        String filtro = termino.toLowerCase();
        datos.setAll(service.listarTodos().stream()
                .filter(v -> String.valueOf(v.getClienteId()).contains(filtro)
                        || v.getFecha().toString().contains(filtro)
                        || String.valueOf(v.getTotal()).contains(filtro))
                .toList());
    }

    @FXML
    private void guardar() {
        try {
            Venta venta = leerFormulario();
            if (modoNuevo) {
                service.agregar(venta);
                AlertUtil.info("Venta", "Venta registrada.");
            } else {
                service.actualizar(venta);
                AlertUtil.info("Venta", "Venta actualizada.");
            }
            mostrarVentas();
            limpiarFormulario();
        } catch (IllegalArgumentException e) {
            AlertUtil.error("Validacion", e.getMessage());
        }
    }

    @FXML
    private void eliminar() {
        if (seleccionado == null) {
            AlertUtil.error("Seleccion", "Seleccione una venta de la tabla.");
            return;
        }
        if (!AlertUtil.confirmar("Eliminar venta",
                "Eliminar venta #" + seleccionado.getId() + "?")) {
            return;
        }
        try {
            service.eliminar(seleccionado.getId());
            mostrarVentas();
            limpiarFormulario();
            AlertUtil.info("Venta", "Venta eliminada.");
        } catch (IllegalArgumentException e) {
            AlertUtil.error("Error", e.getMessage());
        }
    }

    @FXML
    private void imprimirTicket() {
        if (seleccionado == null) {
            AlertUtil.error("Seleccion", "Seleccione una venta para imprimir el ticket.");
            return;
        }
        String ticket = generarTicket(seleccionado);
        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle("Ticket de venta");
        alert.setHeaderText("Ticket de venta #" + seleccionado.getId());
        alert.setContentText(ticket);
        TextArea area = new TextArea(ticket);
        area.setEditable(false);
        area.setWrapText(true);
        area.setMaxWidth(Double.MAX_VALUE);
        area.setMaxHeight(Double.MAX_VALUE);
        alert.getDialogPane().setExpandableContent(area);
        alert.getDialogPane().setExpanded(true);
        alert.showAndWait();
    }

    private String generarTicket(Venta venta) {
        String fecha = venta.getFecha() != null ? venta.getFecha().toString() : "-";
        StringBuilder ticket = new StringBuilder();
        ticket.append("==============================\n");
        ticket.append("TICKET DE VENTA\n");
        ticket.append("==============================\n");
        ticket.append("Venta ID: ").append(venta.getId()).append("\n");
        ticket.append("Cliente ID: ").append(venta.getClienteId()).append("\n");
        ticket.append("Fecha: ").append(fecha).append("\n");
        ticket.append("------------------------------\n");
        ticket.append("Detalle de medicamentos:\n");
        ticket.append("  - No hay detalles de productos registrados para esta venta.\n");
        ticket.append("------------------------------\n");
        ticket.append(String.format("Total: S/. %.2f\n", venta.getTotal()));
        ticket.append("==============================\n");
        return ticket.toString();
    }

    @FXML
    private void limpiar() {
        limpiarFormulario();
    }

    private void mostrarVentas() {
        datos.setAll(service.listarTodos());
    }

    private Venta leerFormulario() {
        Venta v = new Venta();
        if (!modoNuevo && seleccionado != null) {
            v.setId(seleccionado.getId());
        }
        String clienteIdText = txtClienteId.getText().trim();
        if (!clienteIdText.matches("\\d+")) {
            throw new IllegalArgumentException("El ID del cliente debe ser un numero entero.");
        }
        v.setClienteId(Long.parseLong(clienteIdText));
        LocalDate fecha = txtFecha.getValue();
        if (fecha == null) {
            throw new IllegalArgumentException("La fecha es obligatoria.");
        }
        v.setFecha(fecha);
        try {
            v.setTotal(Double.parseDouble(txtTotal.getText().trim()));
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException("El total debe ser un numero valido.");
        }
        return v;
    }

    private void cargarFormulario(Venta v) {
        txtClienteId.setText(String.valueOf(v.getClienteId()));
        txtFecha.setValue(v.getFecha());
        txtTotal.setText(String.valueOf(v.getTotal()));
    }

    private void limpiarFormulario() {
        seleccionado = null;
        modoNuevo = true;
        tabla.getSelectionModel().clearSelection();
        txtBuscar.clear();
        txtClienteId.clear();
        txtFecha.setValue(LocalDate.now());
        txtTotal.clear();
        lblModo.setText("Nueva venta");
        btnGuardar.setText("Guardar");
        txtClienteId.requestFocus();
    }
}
