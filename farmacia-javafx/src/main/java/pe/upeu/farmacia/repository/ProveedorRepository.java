package pe.upeu.farmacia.repository;

import pe.upeu.farmacia.config.DatabaseConfig;
import pe.upeu.farmacia.model.Proveedor;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class ProveedorRepository {

    public List<Proveedor> listarTodos() {
        String sql = "SELECT * FROM proveedores ORDER BY razon_social";
        List<Proveedor> lista = new ArrayList<>();
        try (Connection con = DatabaseConfig.getConnection();
             PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                lista.add(mapearFila(rs));
            }
        } catch (SQLException e) {
            throw new RuntimeException("Error al listar proveedores: " + e.getMessage(), e);
        }
        return lista;
    }

    public Optional<Proveedor> buscarPorId(Long id) {
        String sql = "SELECT * FROM proveedores WHERE id = ?";
        try (Connection con = DatabaseConfig.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setLong(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return Optional.of(mapearFila(rs));
                }
            }
        } catch (SQLException e) {
            throw new RuntimeException("Error al buscar proveedor: " + e.getMessage(), e);
        }
        return Optional.empty();
    }

    public Optional<Proveedor> buscarPorRuc(String ruc) {
        String sql = "SELECT * FROM proveedores WHERE ruc = ?";
        try (Connection con = DatabaseConfig.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, ruc);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return Optional.of(mapearFila(rs));
                }
            }
        } catch (SQLException e) {
            throw new RuntimeException("Error al buscar proveedor por RUC: " + e.getMessage(), e);
        }
        return Optional.empty();
    }

    public Proveedor guardar(Proveedor proveedor) {
        String sql = "INSERT INTO proveedores (razon_social, ruc, telefono, email, direccion) VALUES (?, ?, ?, ?, ?)";
        try (Connection con = DatabaseConfig.getConnection();
             PreparedStatement ps = con.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            bindProveedor(ps, proveedor);
            ps.executeUpdate();
            try (ResultSet keys = ps.getGeneratedKeys()) {
                if (keys.next()) {
                    proveedor.setId(keys.getLong(1));
                }
            }
        } catch (SQLException e) {
            throw new RuntimeException("Error al guardar proveedor: " + e.getMessage(), e);
        }
        return proveedor;
    }

    public void actualizar(Proveedor proveedor) {
        String sql = "UPDATE proveedores SET razon_social=?, ruc=?, telefono=?, email=?, direccion=? WHERE id=?";
        try (Connection con = DatabaseConfig.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            bindProveedor(ps, proveedor);
            ps.setLong(6, proveedor.getId());
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new RuntimeException("Error al actualizar proveedor: " + e.getMessage(), e);
        }
    }

    public void eliminar(Long id) {
        String sql = "DELETE FROM proveedores WHERE id = ?";
        try (Connection con = DatabaseConfig.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setLong(1, id);
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new RuntimeException("Error al eliminar proveedor: " + e.getMessage(), e);
        }
    }

    private void bindProveedor(PreparedStatement ps, Proveedor proveedor) throws SQLException {
        ps.setString(1, proveedor.getRazonSocial());
        ps.setString(2, proveedor.getRuc());
        ps.setString(3, proveedor.getTelefono());
        ps.setString(4, proveedor.getEmail());
        ps.setString(5, proveedor.getDireccion());
    }

    private Proveedor mapearFila(ResultSet rs) throws SQLException {
        return new Proveedor(
                rs.getLong("id"),
                rs.getString("razon_social"),
                rs.getString("ruc"),
                rs.getString("telefono"),
                rs.getString("email"),
                rs.getString("direccion")
        );
    }
}
