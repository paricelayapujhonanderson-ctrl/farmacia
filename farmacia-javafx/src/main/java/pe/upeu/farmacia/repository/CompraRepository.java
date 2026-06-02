package pe.upeu.farmacia.repository;

import pe.upeu.farmacia.config.DatabaseConfig;
import pe.upeu.farmacia.model.Compra;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class CompraRepository {

    public List<Compra> listarTodos() {
        String sql = "SELECT * FROM compras ORDER BY fecha DESC";
        List<Compra> lista = new ArrayList<>();
        try (Connection con = DatabaseConfig.getConnection();
             PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                lista.add(mapearFila(rs));
            }
        } catch (SQLException e) {
            throw new RuntimeException("Error al listar compras: " + e.getMessage(), e);
        }
        return lista;
    }

    public Optional<Compra> buscarPorId(Long id) {
        String sql = "SELECT * FROM compras WHERE id = ?";
        try (Connection con = DatabaseConfig.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setLong(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return Optional.of(mapearFila(rs));
                }
            }
        } catch (SQLException e) {
            throw new RuntimeException("Error al buscar compra: " + e.getMessage(), e);
        }
        return Optional.empty();
    }

    public Compra guardar(Compra compra) {
        String sql = "INSERT INTO compras (proveedor_id, fecha, total) VALUES (?, ?, ?)";
        try (Connection con = DatabaseConfig.getConnection();
             PreparedStatement ps = con.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            bindCompra(ps, compra);
            ps.executeUpdate();
            try (ResultSet keys = ps.getGeneratedKeys()) {
                if (keys.next()) {
                    compra.setId(keys.getLong(1));
                }
            }
        } catch (SQLException e) {
            throw new RuntimeException("Error al guardar compra: " + e.getMessage(), e);
        }
        return compra;
    }

    public void actualizar(Compra compra) {
        String sql = "UPDATE compras SET proveedor_id=?, fecha=?, total=? WHERE id=?";
        try (Connection con = DatabaseConfig.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            bindCompra(ps, compra);
            ps.setLong(4, compra.getId());
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new RuntimeException("Error al actualizar compra: " + e.getMessage(), e);
        }
    }

    public void eliminar(Long id) {
        String sql = "DELETE FROM compras WHERE id = ?";
        try (Connection con = DatabaseConfig.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setLong(1, id);
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new RuntimeException("Error al eliminar compra: " + e.getMessage(), e);
        }
    }

    private void bindCompra(PreparedStatement ps, Compra compra) throws SQLException {
        ps.setLong(1, compra.getProveedorId());
        ps.setString(2, compra.getFecha().toString());
        ps.setDouble(3, compra.getTotal());
    }

    private Compra mapearFila(ResultSet rs) throws SQLException {
        return new Compra(
                rs.getLong("id"),
                rs.getLong("proveedor_id"),
                LocalDate.parse(rs.getString("fecha")),
                rs.getDouble("total")
        );
    }
}
