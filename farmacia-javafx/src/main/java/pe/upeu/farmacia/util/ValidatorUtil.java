package pe.upeu.farmacia.util;

import pe.upeu.farmacia.model.Cliente;
import pe.upeu.farmacia.model.Compra;
import pe.upeu.farmacia.model.Medicamento;
import pe.upeu.farmacia.model.Proveedor;
import pe.upeu.farmacia.model.Venta;

public final class ValidatorUtil {

    private ValidatorUtil() { }

    // valida los campos del medicamento
    public static void validarMedicamento(Medicamento m) {
        if (m.getNombre() == null ||
                m.getNombre().isBlank()) {
            throw new IllegalArgumentException(
                    "El nombre es obligatorio.");
        }
        if (m.getCategoria() == null ||
                m.getCategoria().isBlank()) {
            throw new IllegalArgumentException(
                    "La categoria es obligatoria.");
        }
        if (m.getMarca() == null ||
                m.getMarca().isBlank()) {
            throw new IllegalArgumentException(
                    "La marca es obligatoria.");
        }
        if (m.getPrecioCompra() <= 0) {
            throw new IllegalArgumentException(
                    "El precio de compra debe ser mayor a 0.");
        }
        if (m.getPrecioVenta() <= 0) {
            throw new IllegalArgumentException(
                    "El precio de venta debe ser mayor a 0.");
        }
        if (m.getStock() < 0) {
            throw new IllegalArgumentException(
                    "El stock no puede ser negativo.");
        }
        if (m.getFechaVencimiento() == null ||
                m.getFechaVencimiento().isBlank()) {
            throw new IllegalArgumentException(
                    "La fecha de vencimiento es obligatoria.");
        }
    }

    // valida los campos del cliente
    public static void validarCliente(Cliente c) {
        if (c.getDni() == null || c.getDni().isBlank()) {
            throw new IllegalArgumentException("El DNI es obligatorio.");
        }
        String dni = c.getDni().trim();
        if (!dni.matches("\\d{8}")) {
            throw new IllegalArgumentException("El DNI debe tener exactamente 8 digitos.");
        }
        c.setDni(dni);
        if (c.getNombre() == null || c.getNombre().isBlank()) {
            throw new IllegalArgumentException("El nombre es obligatorio.");
        }
        if (c.getApellido() == null || c.getApellido().isBlank()) {
            throw new IllegalArgumentException("El apellido es obligatorio.");
        }
    }

    public static void validarProveedor(Proveedor p) {
        validarCampoObligatorio(p.getRazonSocial(), "Razon social");
        validarCampoObligatorio(p.getRuc(), "RUC");
        validarCampoObligatorio(p.getTelefono(), "Telefono");
        validarCampoObligatorio(p.getEmail(), "Email");
        validarCampoObligatorio(p.getDireccion(), "Direccion");
    }

    public static void validarCompra(Compra c) {
        if (c.getProveedorId() == null) {
            throw new IllegalArgumentException("El proveedor es obligatorio.");
        }
        if (c.getFecha() == null) {
            throw new IllegalArgumentException("La fecha es obligatoria.");
        }
        if (c.getTotal() < 0) {
            throw new IllegalArgumentException("El total no puede ser negativo.");
        }
    }

    public static void validarVenta(Venta v) {
        if (v.getClienteId() == null) {
            throw new IllegalArgumentException("El cliente es obligatorio.");
        }
        if (v.getFecha() == null) {
            throw new IllegalArgumentException("La fecha es obligatoria.");
        }
        if (v.getTotal() < 0) {
            throw new IllegalArgumentException("El total no puede ser negativo.");
        }
    }

    // valida campo obligatorio generico
    public static void validarCampoObligatorio(
            String valor, String nombreCampo) {
        if (valor == null || valor.isBlank()) {
            throw new IllegalArgumentException(
                    nombreCampo + " es obligatorio.");
        }
    }
}
