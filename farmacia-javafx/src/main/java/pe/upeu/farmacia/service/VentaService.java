package pe.upeu.farmacia.service;

import pe.upeu.farmacia.model.Venta;
import pe.upeu.farmacia.repository.VentaRepository;
import pe.upeu.farmacia.util.ValidatorUtil;

import java.util.List;

public class VentaService {

    private final VentaRepository repository = new VentaRepository();

    public List<Venta> listarTodos() {
        return repository.listarTodos();
    }

    public Venta agregar(Venta venta) {
        ValidatorUtil.validarVenta(venta);
        return repository.guardar(venta);
    }

    public Venta actualizar(Venta venta) {
        ValidatorUtil.validarVenta(venta);
        if (venta.getId() == null) {
            throw new IllegalArgumentException("La venta no tiene ID para actualizar.");
        }
        if (repository.buscarPorId(venta.getId()).isEmpty()) {
            throw new IllegalArgumentException("Venta no encontrada.");
        }
        repository.actualizar(venta);
        return venta;
    }

    public void eliminar(long id) {
        if (repository.buscarPorId(id).isEmpty()) {
            throw new IllegalArgumentException("Venta no encontrada.");
        }
        repository.eliminar(id);
    }
}
