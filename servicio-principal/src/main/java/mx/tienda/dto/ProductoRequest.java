package mx.tienda.dto;

import jakarta.validation.constraints.Digits;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;
import java.math.BigDecimal;

public record ProductoRequest(
        @NotBlank @Size(max = 255) String nombre,
        @NotNull @Positive @Digits(integer = 8, fraction = 2) BigDecimal precio,
        @NotNull Long categoriaId) {
}
