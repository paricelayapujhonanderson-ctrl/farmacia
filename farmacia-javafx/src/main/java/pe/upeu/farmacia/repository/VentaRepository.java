package pe.upeu.farmacia.repository;

import pe.upeu.farmacia.config.DatabaseConfig;
import pe.upeu.farmacia.model.Venta;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class VentaRepository {

    public List<Venta> listarTodos() {
        String sql = "SELECT * FROM ventas ORDER BY fecha DESC";
        List<Venta> lista = new ArrayList<>();
        try (Connection con = DatabaseConfig.getConnection();
             PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                lista.add(mapearFila(rs));
            }
        } catch (SQLException e) {
            throw new RuntimeException("Error al listar ventas: " + e.getMessage(), e);
        }
        return lista;
    }

    public Optional<Venta> buscarPorId(Long id) {
        String sql = "SELECT * FROM ventas WHERE id = ?";
        try (Connection con = DatabaseConfig.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setLong(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return Optional.of(mapearFila(rs));
                }
            }
        } catch (SQLException e) {
            throw new RuntimeException("Error al buscar venta: " + e.getMessage(), e);
        }
        return Optional.empty();
    }

    public Venta guardar(Venta venta) {
        String sql = "INSERT INTO ventas (cliente_id, fecha, total) VALUES (?, ?, ?)";
        try (Connection con = DatabaseConfig.getConnection();
             PreparedStatement ps = con.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            bindVenta(ps, venta);
            ps.executeUpdate();
            try (ResultSet keys = ps.getGeneratedKeys()) {
                if (keys.next()) {
                    venta.setId(keys.getLong(1));
                }
            }
        } catch (SQLException e) {
            throw new RuntimeException("Error al guardar venta: " + e.getMessage(), e);
        }
        return venta;
    }

    public void actualizar(Venta venta) {
        String sql = "UPDATE ventas SET cliente_id=?, fecha=?, total=? WHERE id=?";
        try (Connection con = DatabaseConfig.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            bindVenta(ps, venta);
            ps.setLong(4, venta.getId());
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new RuntimeException("Error al actualizar venta: " + e.getMessage(), e);
        }
    }

    public void eliminar(Long id) {
        String sql = "DELETE FROM ventas WHERE id = ?";
        try (Connection con = DatabaseConfig.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setLong(1, id);
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new RuntimeException("Error al eliminar venta: " + e.getMessage(), e);
        }
    }

    private void bindVenta(PreparedStatement ps, Venta venta) throws SQLException {
        ps.setLong(1, venta.getClienteId());
        ps.setString(2, venta.getFecha().toString());
        ps.setDouble(3, venta.getTotal());
    }

    private Venta mapearFila(ResultSet rs) throws SQLException {
        return new Venta(
                rs.getLong("id"),
                rs.getLong("cliente_id"),
                LocalDate.parse(rs.getString("fecha")),
                rs.getDouble("total")
        );
    }
}
