package pe.upeu.farmacia.model;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class CompraDetalle {

    private Long id;
    private Long compraId;
    private Long medicamentoId;
    private int cantidad;
    private double precioUnitario;
}
