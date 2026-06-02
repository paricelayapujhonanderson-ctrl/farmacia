package pe.upeu.farmacia.controller;

import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;
import pe.upeu.farmacia.Main;
import pe.upeu.farmacia.config.AppContext;
import pe.upeu.farmacia.model.Usuario;
import pe.upeu.farmacia.service.UsuarioService;
import pe.upeu.farmacia.util.AlertUtil;
import pe.upeu.farmacia.util.SessionManager;

import java.io.IOException;
import java.util.Optional;

public class LoginController {

    @FXML private TextField txtUsuario;
    @FXML private PasswordField txtPassword;
    @FXML private ComboBox<String> cmbRol;
    @FXML private Label lblMensaje;

    private final UsuarioService service = AppContext.getInstance().getUsuarioService();

    @FXML
    private void initialize() {
        cmbRol.setItems(FXCollections.observableArrayList("ADMIN", "VENDEDOR"));
        cmbRol.getSelectionModel().selectFirst();
    }

    @FXML
    private void iniciarSesion() {
        lblMensaje.setText("");
        String username = txtUsuario.getText().trim();
        String password = txtPassword.getText();
        String rol = cmbRol.getValue();

        try {
            Optional<Usuario> usuarioOpt = service.autenticar(username, password, rol);
            if (usuarioOpt.isPresent()) {
                SessionManager.setUsuarioLogueado(usuarioOpt.get());
                lblMensaje.setStyle("-fx-text-fill: #198754;");
                lblMensaje.setText("Acceso concedido. Cargando...");
                Main.mostrarMenu();
            } else {
                lblMensaje.setStyle("-fx-text-fill: #dc3545;");
                lblMensaje.setText("Usuario, contrasena o rol incorrectos.");
            }
        } catch (IllegalArgumentException e) {
            lblMensaje.setStyle("-fx-text-fill: #dc3545;");
            lblMensaje.setText(e.getMessage());
        } catch (IOException e) {
            AlertUtil.error("Error", "No se pudo abrir el menu: " + e.getMessage());
        }
    }
}
