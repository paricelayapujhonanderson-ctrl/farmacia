package pe.upeu.farmacia.util;

import pe.upeu.farmacia.model.Usuario;

public final class SessionManager {

    private static Usuario usuarioLogueado;

    private SessionManager() {
    }

    public static Usuario getUsuarioLogueado() {
        return usuarioLogueado;
    }

    public static void setUsuarioLogueado(Usuario usuario) {
        usuarioLogueado = usuario;
    }

    public static void cerrarSesion() {
        usuarioLogueado = null;
    }

    public static boolean isLogueado() {
        return usuarioLogueado != null;
    }
}
