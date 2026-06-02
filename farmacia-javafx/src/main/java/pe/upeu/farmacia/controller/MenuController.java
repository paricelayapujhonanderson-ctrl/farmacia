package pe.upeu.farmacia.controller;

import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import pe.upeu.farmacia.Main;
import pe.upeu.farmacia.model.Usuario;
import pe.upeu.farmacia.util.SessionManager;

import java.io.IOException;

public class MenuController {

    @FXML private BorderPane rootPane;
    @FXML private VBox barraSuperior;
    @FXML private StackPane contenido;
    @FXML private Label lblEstado;
    @FXML private Button btnMedicamentos;
    @FXML private Button btnClientes;
    @FXML private Button btnProveedores;
    @FXML private Button btnCompras;
    @FXML private Button btnVentas;
    @FXML private Button btnReportes;

    @FXML
    private void initialize() {
        Usuario usuario = SessionManager.getUsuarioLogueado();
        if (usuario != null) {
            lblEstado.setText("Usuario: " + usuario.getUsername() + " | Rol: " + usuario.getRol());
            if ("VENDEDOR".equalsIgnoreCase(usuario.getRol())) {
                aplicarEstiloVendedor();
                ocultar(btnProveedores);
                ocultar(btnCompras);
                ocultar(btnReportes);
                mostrarVentas();
                return;
            }
        } else {
            lblEstado.setText("Sin sesion activa");
        }
        mostrarMedicamentos();
    }

    @FXML private void mostrarMedicamentos() {
        cargarVista("/fxml/medicamentos.fxml", "Medicamentos");
    }

    @FXML private void mostrarClientes() {
        cargarVista("/fxml/clientes.fxml", "Clientes");
    }

    @FXML private void mostrarProveedores() {
        cargarVista("/fxml/proveedores.fxml", "Proveedores");
    }

    @FXML private void mostrarCompras() {
        cargarVista("/fxml/compras.fxml", "Compras");
    }

    @FXML private void mostrarVentas() {
        cargarVista("/fxml/ventas.fxml", "Ventas");
    }

    @FXML private void mostrarReportes() {
        cargarVista("/fxml/reportes.fxml", "Reportes");
    }

    @FXML
    private void cerrarSesion() {
        SessionManager.cerrarSesion();
        try {
            Main.mostrarLogin();
        } catch (IOException e) {
            lblEstado.setText("Error al cerrar sesion: " + e.getMessage());
        }
    }

    private void ocultar(Button boton) {
        if (boton != null) {
            boton.setVisible(false);
            boton.setManaged(false);
        }
    }

    private void cargarVista(String ruta, String modulo) {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource(ruta));
            Parent vista = loader.load();
            contenido.getChildren().setAll(vista);

            Usuario u = SessionManager.getUsuarioLogueado();
            String userStr = u != null ? " | Usuario: " + u.getUsername() + " (" + u.getRol() + ")" : "";
            lblEstado.setText("Modulo activo: " + modulo + userStr);
        } catch (IOException e) {
            lblEstado.setText("Error al cargar " + modulo);
            throw new RuntimeException("No se pudo cargar la vista: " + ruta, e);
        }
    }

    private void aplicarEstiloVendedor() {
        if (rootPane != null) {
            rootPane.getStyleClass().add("vendedor-root");
        }
        if (barraSuperior != null) {
            barraSuperior.getStyleClass().add("barra-vendedor");
        }
    }
}
