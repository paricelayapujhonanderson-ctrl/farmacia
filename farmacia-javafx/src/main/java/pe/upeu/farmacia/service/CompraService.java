package pe.upeu.farmacia.service;

import pe.upeu.farmacia.model.Compra;
import pe.upeu.farmacia.repository.CompraRepository;
import pe.upeu.farmacia.util.ValidatorUtil;

import java.util.List;

public class CompraService {

    private final CompraRepository repository = new CompraRepository();

    public List<Compra> listarTodos() {
        return repository.listarTodos();
    }

    public Compra agregar(Compra compra) {
        ValidatorUtil.validarCompra(compra);
        return repository.guardar(compra);
    }

    public Compra actualizar(Compra compra) {
        ValidatorUtil.validarCompra(compra);
        if (compra.getId() == null) {
            throw new IllegalArgumentException("La compra no tiene ID para actualizar.");
        }
        if (repository.buscarPorId(compra.getId()).isEmpty()) {
            throw new IllegalArgumentException("Compra no encontrada.");
        }
        repository.actualizar(compra);
        return compra;
    }

    public void eliminar(long id) {
        if (repository.buscarPorId(id).isEmpty()) {
            throw new IllegalArgumentException("Compra no encontrada.");
        }
        repository.eliminar(id);
    }
}
