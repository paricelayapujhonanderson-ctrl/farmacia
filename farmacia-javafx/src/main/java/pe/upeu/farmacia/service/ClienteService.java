package pe.upeu.farmacia.service;

import pe.upeu.farmacia.model.Cliente;
import pe.upeu.farmacia.repository.ClienteRepository;
import pe.upeu.farmacia.util.ValidatorUtil;

import java.util.List;

public class ClienteService {

    private final ClienteRepository repository = new ClienteRepository();

    public List<Cliente> listarTodos() {
        return repository.listarTodos();
    }

    public List<Cliente> buscar(String termino) {
        if (termino == null || termino.isBlank()) {
            return repository.listarTodos();
        }
        return repository.buscar(termino.trim());
    }

    public Cliente agregar(Cliente c) {
        ValidatorUtil.validarCliente(c);
        if (repository.buscarPorDni(c.getDni()).isPresent()) {
            throw new IllegalArgumentException("Ya existe un cliente con ese DNI.");
        }
        return repository.guardar(c);
    }

    public Cliente actualizar(Cliente c) {
        ValidatorUtil.validarCliente(c);
        if (c.getId() == null) {
            throw new IllegalArgumentException("El cliente no tiene ID para actualizar.");
        }
        if (repository.buscarPorId(c.getId()).isEmpty()) {
            throw new IllegalArgumentException("Cliente no encontrado.");
        }
        repository.buscarPorDni(c.getDni()).ifPresent(existente -> {
            if (!existente.getId().equals(c.getId())) {
                throw new IllegalArgumentException("Ya existe otro cliente con ese DNI.");
            }
        });
        repository.actualizar(c);
        return c;
    }

    public void eliminar(long id) {
        if (repository.buscarPorId(id).isEmpty()) {
            throw new IllegalArgumentException("Cliente no encontrado.");
        }
        repository.eliminar(id);
    }
}
