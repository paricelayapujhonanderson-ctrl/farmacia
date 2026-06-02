package pe.upeu.farmacia.service;

import pe.upeu.farmacia.model.Medicamento;
import pe.upeu.farmacia.repository.MedicamentoRepository;

import java.util.List;
import java.util.Optional;

// SERVICE - Maneja la logica de negocio
// PILAR POO: ABSTRACCION
// El Controller no sabe como funciona el Repository
// El Service es el intermediario
public class MedicamentoService {

    // ABSTRACCION: el controller solo llama
    // metodos simples sin saber el SQL
    private final MedicamentoRepository repository =
            new MedicamentoRepository();

    // CREAR - guarda un nuevo medicamento
    // valida los datos antes de guardar
    public void guardar(Medicamento m) {
        // validaciones de campos obligatorios
        validar(m);
        repository.guardar(m);
    }

    // LEER - obtiene todos los medicamentos
    public List<Medicamento> listarTodos() {
        return repository.listarTodos();
    }

    // LEER - busca por id
    // Optional evita NullPointerException
    public Optional<Medicamento> buscarPorId(Long id) {
        return repository.buscarPorId(id);
    }

    // LEER - busca por nombre, marca o categoria
    public List<Medicamento> buscar(String termino) {
        if (termino == null || termino.isBlank()) {
            // si no hay termino devuelve todos
            return repository.listarTodos();
        }
        return repository.buscar(termino);
    }

    // ACTUALIZAR - modifica un medicamento existente
    public void actualizar(Medicamento m) {
        validar(m);
        repository.actualizar(m);
    }

    // ACTUALIZAR STOCK - cuando hay compras
    // Stock Nuevo = Stock Actual + Cantidad Comprada
    public void aumentarStock(Long id, int cantidad) {
        if (cantidad <= 0) {
            throw new IllegalArgumentException(
                    "La cantidad debe ser mayor a 0");
        }
        // busca el medicamento actual
        Optional<Medicamento> optional =
                repository.buscarPorId(id);
        if (optional.isEmpty()) {
            throw new IllegalArgumentException(
                    "Medicamento no encontrado");
        }
        Medicamento m = optional.get();
        // Stock Nuevo = Stock Actual + Cantidad Comprada
        int nuevoStock = m.getStock() + cantidad;
        repository.actualizarStock(id, nuevoStock);
    }

    // ACTUALIZAR STOCK - cuando hay ventas
    // Stock Nuevo = Stock Actual - Cantidad Vendida
    public void reducirStock(Long id, int cantidad) {
        if (cantidad <= 0) {
            throw new IllegalArgumentException(
                    "La cantidad debe ser mayor a 0");
        }
        Optional<Medicamento> optional =
                repository.buscarPorId(id);
        if (optional.isEmpty()) {
            throw new IllegalArgumentException(
                    "Medicamento no encontrado");
        }
        Medicamento m = optional.get();
        // verifica que haya suficiente stock
        if (m.getStock() < cantidad) {
            throw new IllegalArgumentException(
                    "Stock insuficiente. Stock actual: "
                            + m.getStock());
        }
        // Stock Nuevo = Stock Actual - Cantidad Vendida
        int nuevoStock = m.getStock() - cantidad;
        repository.actualizarStock(id, nuevoStock);
    }

    // ELIMINAR - borra un medicamento por id
    public void eliminar(Long id) {
        // verifica que exista antes de eliminar
        if (repository.buscarPorId(id).isEmpty()) {
            throw new IllegalArgumentException(
                    "Medicamento no encontrado");
        }
        repository.eliminar(id);
    }

    // VALIDACION - verifica que los datos sean correctos
    // se llama antes de guardar o actualizar
    private void validar(Medicamento m) {
        if (m.getNombre() == null ||
                m.getNombre().isBlank()) {
            throw new IllegalArgumentException(
                    "El nombre es obligatorio");
        }
        if (m.getMarca() == null ||
                m.getMarca().isBlank()) {
            throw new IllegalArgumentException(
                    "La marca es obligatoria");
        }
        if (m.getCategoria() == null ||
                m.getCategoria().isBlank()) {
            throw new IllegalArgumentException(
                    "La categoria es obligatoria");
        }
        if (m.getPrecioCompra() <= 0) {
            throw new IllegalArgumentException(
                    "El precio de compra debe ser mayor a 0");
        }
        if (m.getPrecioVenta() <= 0) {
            throw new IllegalArgumentException(
                    "El precio de venta debe ser mayor a 0");
        }
        if (m.getStock() < 0) {
            throw new IllegalArgumentException(
                    "El stock no puede ser negativo");
        }
        if (m.getFechaVencimiento() == null ||
                m.getFechaVencimiento().isBlank()) {
            throw new IllegalArgumentException(
                    "La fecha de vencimiento es obligatoria");
        }
    }
}