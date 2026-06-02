package pe.upeu.farmacia;

import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.stage.Stage;
import pe.upeu.farmacia.config.DatabaseConfig;

import java.io.IOException;
import java.util.Objects;

public class Main extends Application {

    private static Stage primaryStage;

    @Override
    public void start(Stage stage) throws IOException {
        primaryStage = stage;
        DatabaseConfig.inicializar();
        mostrarLogin();
    }

    public static void mostrarLogin() throws IOException {
        FXMLLoader loader = new FXMLLoader(Main.class.getResource("/fxml/login.fxml"));
        Parent root = loader.load();
        Scene scene = new Scene(root, 420, 520);
        scene.getStylesheets().add(
                Objects.requireNonNull(Main.class.getResource("/css/estilos.css")).toExternalForm());

        primaryStage.setTitle("Iniciar sesion - Sistema de Farmacia");
        primaryStage.setMinWidth(400);
        primaryStage.setMinHeight(500);
        primaryStage.setScene(scene);
        primaryStage.centerOnScreen();
        primaryStage.show();
    }

    public static void mostrarMenu() throws IOException {
        FXMLLoader loader = new FXMLLoader(Main.class.getResource("/fxml/menu.fxml"));
        Parent root = loader.load();
        Scene scene = new Scene(root, 1150, 720);
        scene.getStylesheets().add(
                Objects.requireNonNull(Main.class.getResource("/css/estilos.css")).toExternalForm());

        primaryStage.setTitle("Sistema de Gestion de Farmacia");
        primaryStage.setMinWidth(950);
        primaryStage.setMinHeight(620);
        primaryStage.setScene(scene);
        primaryStage.centerOnScreen();
        primaryStage.show();
    }

    public static void main(String[] args) {
        launch(args);
    }
}
