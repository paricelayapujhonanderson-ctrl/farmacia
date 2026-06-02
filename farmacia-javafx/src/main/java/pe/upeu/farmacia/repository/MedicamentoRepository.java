package pe.upeu.farmacia.repository;

import pe.upeu.farmacia.config.DatabaseConfig;
import pe.upeu.farmacia.model.Medicamento;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

// REPOSITORY - Maneja todas las operaciones con SQLite
// PILAR POO: ABSTRACCION
// Oculta la complejidad del SQL al Service
public class MedicamentoRepository {

    // CREATE - guarda un nuevo medicamento en SQLite
    // try-with-resources: cierra conexion automaticamente
    public void guardar(Medicamento m) {
        String sql = """
            INSERT INTO medicamentos
            (nombre, categoria, marca, precio_compra,
             precio_venta, stock, fecha_vencimiento)
            VALUES (?, ?, ?, ?, ?, ?, ?)
        """;
        // try-with-resources garantiza cierre automatico
        try (Connection con = DatabaseConfig.getConnection();
             PreparedStatement ps = con.prepareStatement(
                     sql, Statement.RETURN_GENERATED_KEYS)) {

            // asigna los valores a los ?
            ps.setString(1, m.getNombre());
            ps.setString(2, m.getCategoria());
            ps.setString(3, m.getMarca());
            ps.setDouble(4, m.getPrecioCompra());
            ps.setDouble(5, m.getPrecioVenta());
            ps.setInt(6, m.getStock());
            ps.setString(7, m.getFechaVencimiento());

            ps.executeUpdate();

            // obtiene el id generado automaticamente
            try (ResultSet keys = ps.getGeneratedKeys()) {
                if (keys.next()) {
                    m.setId(keys.getLong(1));
                }
            }

        } catch (SQLException e) {
            throw new RuntimeException(
                    "Error al guardar medicamento: "
                            + e.getMessage());
        }
    }

    // READ - obtiene todos los medicamentos
    public List<Medicamento> listarTodos() {
        String sql = "SELECT * FROM medicamentos " +
                "ORDER BY nombre";
        List<Medicamento> lista = new ArrayList<>();

        try (Connection con = DatabaseConfig.getConnection();
             PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            // recorre cada fila y crea objeto Medicamento
            while (rs.next()) {
                lista.add(mapearFila(rs));
            }

        } catch (SQLException e) {
            throw new RuntimeException(
                    "Error al listar medicamentos: "
                            + e.getMessage());
        }
        return lista;
    }

    // READ - busca por id usando Optional
    // Optional evita NullPointerException
    public Optional<Medicamento> buscarPorId(Long id) {
        String sql = "SELECT * FROM medicamentos WHERE id=?";

        try (Connection con = DatabaseConfig.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setLong(1, id);

            try (ResultSet rs = ps.executeQuery()) {
                // if en vez de while porque id es unico
                if (rs.next()) {
                    return Optional.of(mapearFila(rs));
                }
            }

        } catch (SQLException e) {
            throw new RuntimeException(
                    "Error al buscar medicamento: "
                            + e.getMessage());
        }
        // retorna vacio si no encontro
        return Optional.empty();
    }

    // READ - busca por nombre o marca
    public List<Medicamento> buscar(String termino) {
        String sql = """
            SELECT * FROM medicamentos
            WHERE LOWER(nombre) LIKE ?
            OR LOWER(marca) LIKE ?
            OR LOWER(categoria) LIKE ?
            ORDER BY nombre
        """;
        List<Medicamento> lista = new ArrayList<>();
        String patron = "%" + termino.toLowerCase() + "%";

        try (Connection con = DatabaseConfig.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setString(1, patron);
            ps.setString(2, patron);
            ps.setString(3, patron);

            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    lista.add(mapearFila(rs));
                }
            }

        } catch (SQLException e) {
            throw new RuntimeException(
                    "Error al buscar: " + e.getMessage());
        }
        return lista;
    }

    // UPDATE - actualiza un medicamento existente
    public void actualizar(Medicamento m) {
        String sql = """
            UPDATE medicamentos SET
            nombre=?, categoria=?, marca=?,
            precio_compra=?, precio_venta=?,
            stock=?, fecha_vencimiento=?
            WHERE id=?
        """;

        try (Connection con = DatabaseConfig.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setString(1, m.getNombre());
            ps.setString(2, m.getCategoria());
            ps.setString(3, m.getMarca());
            ps.setDouble(4, m.getPrecioCompra());
            ps.setDouble(5, m.getPrecioVenta());
            ps.setInt(6, m.getStock());
            ps.setString(7, m.getFechaVencimiento());
            ps.setLong(8, m.getId());

            ps.executeUpdate();

        } catch (SQLException e) {
            throw new RuntimeException(
                    "Error al actualizar: " + e.getMessage());
        }
    }

    // UPDATE - actualiza solo el stock
    // se llama cuando hay compras o ventas
    public void actualizarStock(Long id, int nuevoStock) {
        String sql = "UPDATE medicamentos SET stock=? " +
                "WHERE id=?";

        try (Connection con = DatabaseConfig.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, nuevoStock);
            ps.setLong(2, id);
            ps.executeUpdate();

        } catch (SQLException e) {
            throw new RuntimeException(
                    "Error al actualizar stock: "
                            + e.getMessage());
        }
    }

    // DELETE - elimina un medicamento por id
    public void eliminar(Long id) {
        String sql = "DELETE FROM medicamentos WHERE id=?";

        try (Connection con = DatabaseConfig.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setLong(1, id);
            ps.executeUpdate();

        } catch (SQLException e) {
            throw new RuntimeException(
                    "Error al eliminar: " + e.getMessage());
        }
    }

    // metodo privado que convierte una fila SQL
    // en un objeto Medicamento
    // ABSTRACCION: oculta el mapeo al resto
    private Medicamento mapearFila(ResultSet rs)
            throws SQLException {
        return new Medicamento(
                rs.getLong("id"),
                rs.getString("nombre"),
                rs.getString("categoria"),
                rs.getString("marca"),
                rs.getDouble("precio_compra"),
                rs.getDouble("precio_venta"),
                rs.getInt("stock"),
                rs.getString("fecha_vencimiento")
        );
    }
}