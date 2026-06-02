package pe.upeu.farmacia.model;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class VentaDetalle {

    private Long id;
    private Long ventaId;
    private Long medicamentoId;
    private int cantidad;
    private double precioUnitario;
}
