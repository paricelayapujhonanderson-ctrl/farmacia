package pe.upeu.farmacia.model;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class Venta {

    private Long id;
    private Long clienteId;
    private LocalDate fecha;
    private double total;
}
