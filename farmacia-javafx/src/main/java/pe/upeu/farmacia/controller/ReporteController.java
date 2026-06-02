package pe.upeu.farmacia.controller;

import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.TextArea;
import pe.upeu.farmacia.report.ReportGenerator;
import pe.upeu.farmacia.util.AlertUtil;

public class ReporteController {

    @FXML private Button btnGenerar;
    @FXML private TextArea txtReporte;

    private final ReportGenerator generator = new ReportGenerator();

    @FXML
    private void initialize() {
        txtReporte.setText("Presione 'Generar reporte' para ver un resumen de ventas y compras.");
    }

    @FXML
    private void generarReporte() {
        try {
            txtReporte.setText(generator.generarResumen());
        } catch (RuntimeException e) {
            AlertUtil.error("Error de reporte", e.getMessage());
        }
    }
}
