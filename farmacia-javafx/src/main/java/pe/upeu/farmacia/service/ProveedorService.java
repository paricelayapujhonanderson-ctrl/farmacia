package pe.upeu.farmacia.service;

import pe.upeu.farmacia.model.Proveedor;
import pe.upeu.farmacia.repository.ProveedorRepository;
import pe.upeu.farmacia.util.ValidatorUtil;

import java.util.List;

public class ProveedorService {

    private final ProveedorRepository repository = new ProveedorRepository();

    public List<Proveedor> listarTodos() {
        return repository.listarTodos();
    }

    public Proveedor agregar(Proveedor proveedor) {
        ValidatorUtil.validarProveedor(proveedor);
        repository.buscarPorRuc(proveedor.getRuc()).ifPresent(existente -> {
            throw new IllegalArgumentException("Ya existe un proveedor con ese RUC.");
        });
        return repository.guardar(proveedor);
    }

    public Proveedor actualizar(Proveedor proveedor) {
        ValidatorUtil.validarProveedor(proveedor);
        if (proveedor.getId() == null) {
            throw new IllegalArgumentException("El proveedor no tiene ID para actualizar.");
        }
        if (repository.buscarPorId(proveedor.getId()).isEmpty()) {
            throw new IllegalArgumentException("Proveedor no encontrado.");
        }
        repository.buscarPorRuc(proveedor.getRuc()).ifPresent(existente -> {
            if (!existente.getId().equals(proveedor.getId())) {
                throw new IllegalArgumentException("Ya existe otro proveedor con ese RUC.");
            }
        });
        repository.actualizar(proveedor);
        return proveedor;
    }

    public void eliminar(long id) {
        if (repository.buscarPorId(id).isEmpty()) {
            throw new IllegalArgumentException("Proveedor no encontrado.");
        }
        repository.eliminar(id);
    }
}
