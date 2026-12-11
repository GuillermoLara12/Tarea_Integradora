package mx.tienda.config;

import java.math.BigDecimal;
import mx.tienda.model.Categoria;
import mx.tienda.model.Producto;
import mx.tienda.repository.CategoriaRepository;
import mx.tienda.repository.ProductoRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class DatosIniciales {

    @Bean
    CommandLineRunner cargar(CategoriaRepository categorias, ProductoRepository productos) {
        return args -> {
            if (categorias.count() > 0) {
                return;
            }
            Categoria electronica = categorias.save(new Categoria("Electronica"));
            Categoria hogar = categorias.save(new Categoria("Hogar"));
            Categoria deportes = categorias.save(new Categoria("Deportes"));
            Categoria ropa = categorias.save(new Categoria("Ropa"));

            productos.save(new Producto("Audifonos Bluetooth", new BigDecimal("599.00"), electronica));
            productos.save(new Producto("Teclado mecanico", new BigDecimal("899.00"), electronica));
            productos.save(new Producto("Licuadora", new BigDecimal("750.00"), hogar));
            productos.save(new Producto("Balon de futbol", new BigDecimal("350.00"), deportes));
            productos.save(new Producto("Sudadera", new BigDecimal("420.00"), ropa));
        };
    }
}
