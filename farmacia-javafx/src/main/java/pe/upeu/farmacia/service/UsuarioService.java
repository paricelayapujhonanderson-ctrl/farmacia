package pe.upeu.farmacia.service;

import pe.upeu.farmacia.model.Usuario;
import pe.upeu.farmacia.repository.UsuarioRepository;

import java.util.Optional;

public class UsuarioService {

    private final UsuarioRepository repository = new UsuarioRepository();

    public Optional<Usuario> autenticar(String username, String password, String rol) {
        if (username == null || username.isBlank()) {
            throw new IllegalArgumentException("El usuario es obligatorio.");
        }
        if (password == null || password.isBlank()) {
            throw new IllegalArgumentException("La contrasena es obligatoria.");
        }
        if (rol == null || rol.isBlank()) {
            throw new IllegalArgumentException("Seleccione un rol.");
        }
        return repository.buscarPorCredenciales(username.trim(), password, rol.trim());
    }
}
