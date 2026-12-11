package mx.tienda.controller;

import jakarta.validation.Valid;
import java.util.List;
import mx.tienda.dto.CategoriaResponse;
import mx.tienda.dto.ProductoRequest;
import mx.tienda.dto.ProductoResponse;
import mx.tienda.service.CatalogoService;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api")
public class CatalogoController {

    private final CatalogoService servicio;

    public CatalogoController(CatalogoService servicio) {
        this.servicio = servicio;
    }

    @GetMapping("/productos")
    public List<ProductoResponse> listar() {
        return servicio.listarProductos();
    }

    @GetMapping("/productos/{id}")
    public ProductoResponse buscar(@PathVariable Long id) {
        return servicio.buscarProducto(id);
    }

    @GetMapping("/categorias")
    public List<CategoriaResponse> categorias() {
        return servicio.listarCategorias();
    }

    @GetMapping("/categorias/{id}/productos")
    public List<ProductoResponse> productosDeCategoria(@PathVariable Long id) {
        return servicio.productosDeCategoria(id);
    }

    @PostMapping("/productos")
    @ResponseStatus(HttpStatus.CREATED)
    public ProductoResponse crear(@Valid @RequestBody ProductoRequest datos) {
        return servicio.crear(datos);
    }
}
