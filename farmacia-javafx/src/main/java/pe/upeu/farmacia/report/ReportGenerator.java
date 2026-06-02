package pe.upeu.farmacia.report;

import pe.upeu.farmacia.config.DatabaseConfig;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

public class ReportGenerator {

    public String generarResumen() {
        int clientes = contarRegistros("clientes");
        int proveedores = contarRegistros("proveedores");
        int ventas = contarRegistros("ventas");
        int compras = contarRegistros("compras");
        double totalVentas = sumarTotal("ventas");
        double totalCompras = sumarTotal("compras");

        return String.format(
                "Resumen de la base de datos:\n" +
                "Clientes registrados: %d\n" +
                "Proveedores registrados: %d\n" +
                "Ventas registradas: %d\n" +
                "Compras registradas: %d\n" +
                "Monto total de ventas: S/. %.2f\n" +
                "Monto total de compras: S/. %.2f\n",
                clientes, proveedores, ventas, compras, totalVentas, totalCompras);
    }

    private int contarRegistros(String tabla) {
        String sql = "SELECT COUNT(*) AS total FROM " + tabla;
        try (Connection con = DatabaseConfig.getConnection();
             PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            if (rs.next()) {
                return rs.getInt("total");
            }
            return 0;
        } catch (SQLException e) {
            throw new RuntimeException("Error al contar registros en " + tabla + ": " + e.getMessage(), e);
        }
    }

    private double sumarTotal(String tabla) {
        String sql = "SELECT SUM(total) AS total FROM " + tabla;
        try (Connection con = DatabaseConfig.getConnection();
             PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            if (rs.next()) {
                return rs.getDouble("total");
            }
            return 0.0;
        } catch (SQLException e) {
            throw new RuntimeException("Error al sumar totales en " + tabla + ": " + e.getMessage(), e);
        }
    }
}
