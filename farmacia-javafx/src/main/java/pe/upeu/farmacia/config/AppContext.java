package pe.upeu.farmacia.config;

import pe.upeu.farmacia.service.ClienteService;
import pe.upeu.farmacia.service.CompraService;
import pe.upeu.farmacia.service.MedicamentoService;
import pe.upeu.farmacia.service.ProveedorService;
import pe.upeu.farmacia.service.UsuarioService;
import pe.upeu.farmacia.service.VentaService;

// AppContext - Provee instancias de los servicios
// Patron Singleton
public class AppContext {

    // instancia unica
    private static AppContext instance;

    // servicios
    private final MedicamentoService medicamentoService;
    private final ClienteService clienteService;
    private final UsuarioService usuarioService;
    private final ProveedorService proveedorService;
    private final CompraService compraService;
    private final VentaService ventaService;

    // constructor privado
    private AppContext() {
        medicamentoService = new MedicamentoService();
        clienteService = new ClienteService();
        usuarioService = new UsuarioService();
        proveedorService = new ProveedorService();
        compraService = new CompraService();
        ventaService = new VentaService();
    }

    // obtiene la instancia unica
    public static AppContext getInstance() {
        if (instance == null) {
            instance = new AppContext();
        }
        return instance;
    }

    // obtiene el servicio de medicamentos
    public MedicamentoService getMedicamentoService() {
        return medicamentoService;
    }

    // obtiene el servicio de clientes
    public ClienteService getClienteService() {
        return clienteService;
    }

    public UsuarioService getUsuarioService() {
        return usuarioService;
    }

    public ProveedorService getProveedorService() {
        return proveedorService;
    }

    public CompraService getCompraService() {
        return compraService;
    }

    public VentaService getVentaService() {
        return ventaService;
    }
}