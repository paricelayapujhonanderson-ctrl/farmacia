package pe.upeu.farmacia.repository;

import pe.upeu.farmacia.config.DatabaseConfig;
import pe.upeu.farmacia.model.Usuario;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.Optional;

public class UsuarioRepository {

    public Optional<Usuario> buscarPorCredenciales(String username, String password, String rol) {
        String sql = """
            SELECT * FROM usuarios
            WHERE LOWER(username) = LOWER(?)
              AND password = ?
              AND UPPER(rol) = UPPER(?)
              AND activo = 1
            """;
        try (Connection con = DatabaseConfig.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, username);
            ps.setString(2, password);
            ps.setString(3, rol);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return Optional.of(mapearFila(rs));
                }
            }
        } catch (SQLException e) {
            throw new RuntimeException("Error al autenticar usuario: " + e.getMessage(), e);
        }
        return Optional.empty();
    }

    private Usuario mapearFila(ResultSet rs) throws SQLException {
        Usuario u = new Usuario();
        u.setId(rs.getLong("id"));
        u.setUsername(rs.getString("username"));
        u.setPassword(rs.getString("password"));
        u.setRol(rs.getString("rol"));
        u.setActivo(rs.getInt("activo") == 1);
        return u;
    }
}
