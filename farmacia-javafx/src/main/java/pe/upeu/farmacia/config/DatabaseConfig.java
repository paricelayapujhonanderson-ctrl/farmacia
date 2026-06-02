package pe.upeu.farmacia.config;

import java.nio.file.Files;
import java.nio.file.Path;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;

public final class DatabaseConfig {

    private static final Path DB_PATH = Path.of("data", "farmacia.db");
    private static final String URL = "jdbc:sqlite:" + DB_PATH.toAbsolutePath();

    private DatabaseConfig() {
    }

    public static Connection getConnection() throws SQLException {
        return DriverManager.getConnection(URL);
    }

    public static void inicializar() {
        try {
            Files.createDirectories(DB_PATH.getParent());
            try (Connection con = getConnection();
                 Statement st = con.createStatement()) {

                st.execute("""
                    CREATE TABLE IF NOT EXISTS medicamentos (
                        id INTEGER PRIMARY KEY AUTOINCREMENT,
                        nombre TEXT NOT NULL,
                        categoria TEXT,
                        marca TEXT,
                        precio_compra REAL NOT NULL DEFAULT 0,
                        precio_venta REAL NOT NULL DEFAULT 0,
                        stock INTEGER NOT NULL DEFAULT 0,
                        fecha_vencimiento TEXT
                    )
                    """);

                st.execute("""
                    CREATE TABLE IF NOT EXISTS clientes (
                        id INTEGER PRIMARY KEY AUTOINCREMENT,
                        dni TEXT NOT NULL UNIQUE,
                        nombre TEXT NOT NULL,
                        apellido TEXT NOT NULL,
                        telefono TEXT,
                        direccion TEXT
                    )
                    """);

                migrarTablaClientes(st);

                st.execute("""
                    CREATE TABLE IF NOT EXISTS usuarios (
                        id INTEGER PRIMARY KEY AUTOINCREMENT,
                        username TEXT NOT NULL UNIQUE,
                        password TEXT NOT NULL,
                        rol TEXT NOT NULL,
                        activo INTEGER NOT NULL DEFAULT 1
                    )
                    """);

                st.execute("""
                    CREATE TABLE IF NOT EXISTS proveedores (
                        id INTEGER PRIMARY KEY AUTOINCREMENT,
                        razon_social TEXT NOT NULL,
                        ruc TEXT NOT NULL UNIQUE,
                        telefono TEXT,
                        email TEXT,
                        direccion TEXT
                    )
                    """);

                st.execute("""
                    CREATE TABLE IF NOT EXISTS compras (
                        id INTEGER PRIMARY KEY AUTOINCREMENT,
                        proveedor_id INTEGER NOT NULL,
                        fecha TEXT NOT NULL,
                        total REAL NOT NULL DEFAULT 0
                    )
                    """);

                st.execute("""
                    CREATE TABLE IF NOT EXISTS ventas (
                        id INTEGER PRIMARY KEY AUTOINCREMENT,
                        cliente_id INTEGER NOT NULL,
                        fecha TEXT NOT NULL,
                        total REAL NOT NULL DEFAULT 0
                    )
                    """);

                ResultSet count = st.executeQuery("SELECT COUNT(*) AS c FROM clientes");
                count.next();
                if (count.getInt("c") == 0) {
                    st.execute("""
                        INSERT INTO clientes (dni, nombre, apellido, telefono, direccion) VALUES
                        ('12345678', 'Maria', 'Gonzalez', '555-0101', 'Calle 10 #5-20'),
                        ('87654321', 'Carlos', 'Rodriguez', '555-0202', 'Av. Central 45'),
                        ('11223344', 'Ana', 'Lopez', '555-0303', 'Barrio Norte 12')
                        """);
                }

                st.execute("""
                    INSERT OR IGNORE INTO usuarios (username, password, rol, activo) VALUES
                        ('admin', 'admin123', 'ADMIN', 1),
                        ('vendedor', 'vendedor123', 'VENDEDOR', 1)
                    """);

                st.execute("UPDATE usuarios SET activo = 1 WHERE username IN ('admin', 'vendedor')");

                count = st.executeQuery("SELECT COUNT(*) AS c FROM proveedores");
                count.next();
                if (count.getInt("c") == 0) {
                    st.execute("""
                        INSERT INTO proveedores (razon_social, ruc, telefono, email, direccion) VALUES
                        ('Distribuidora San Juan', '20100055560', '555-1111', 'contacto@sanjuan.com', 'Av. Principal 123'),
                        ('Proveedora Andina', '20100055561', '555-2222', 'ventas@andina.com', 'Calle Secundaria 45')
                        """);
                }

                count = st.executeQuery("SELECT COUNT(*) AS c FROM compras");
                count.next();
                if (count.getInt("c") == 0) {
                    st.execute("""
                        INSERT INTO compras (proveedor_id, fecha, total) VALUES
                        (1, '2026-05-01', 1200.50),
                        (2, '2026-05-10', 950.00)
                        """);
                }

                count = st.executeQuery("SELECT COUNT(*) AS c FROM ventas");
                count.next();
                if (count.getInt("c") == 0) {
                    st.execute("""
                        INSERT INTO ventas (cliente_id, fecha, total) VALUES
                        (1, '2026-05-05', 800.00),
                        (2, '2026-05-12', 450.00)
                        """);
                }
            }
        } catch (Exception e) {
            throw new RuntimeException("Error al inicializar BD: " + e.getMessage(), e);
        }
    }

    private static void migrarTablaClientes(Statement st) throws SQLException {
        boolean tieneDni = false;
        try (ResultSet rs = st.executeQuery("PRAGMA table_info(clientes)")) {
            while (rs.next()) {
                if ("dni".equalsIgnoreCase(rs.getString("name"))) {
                    tieneDni = true;
                    break;
                }
            }
        }
        if (tieneDni) {
            return;
        }

        st.execute("""
            CREATE TABLE clientes_nueva (
                id INTEGER PRIMARY KEY AUTOINCREMENT,
                dni TEXT NOT NULL UNIQUE,
                nombre TEXT NOT NULL,
                apellido TEXT NOT NULL,
                telefono TEXT,
                direccion TEXT
            )
            """);

        try {
            st.execute("""
                INSERT INTO clientes_nueva (dni, nombre, apellido, telefono, direccion)
                SELECT printf('1%07d', id), nombre, apellido, telefono, direccion
                FROM clientes
                """);
        } catch (SQLException ignored) {
            // Tabla anterior vacia o incompatible
        }

        st.execute("DROP TABLE IF EXISTS clientes");
        st.execute("ALTER TABLE clientes_nueva RENAME TO clientes");
    }
}
