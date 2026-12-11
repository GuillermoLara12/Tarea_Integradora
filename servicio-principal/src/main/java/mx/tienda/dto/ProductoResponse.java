package mx.tienda.dto;

import com.fasterxml.jackson.annotation.JsonInclude;
import java.math.BigDecimal;

@JsonInclude(JsonInclude.Include.NON_NULL)
public record ProductoResponse(
        Long id,
        String nombre,
        BigDecimal precio,
        Long categoriaId,
        String categoria,
        BigDecimal porcentajeDescuento,
        BigDecimal precioFinal) {
}
