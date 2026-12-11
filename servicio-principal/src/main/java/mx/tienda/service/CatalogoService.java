package mx.tienda.service;

import java.util.ArrayList;
import java.util.List;
import mx.tienda.dto.CategoriaResponse;
import mx.tienda.dto.ProductoRequest;
import mx.tienda.dto.ProductoResponse;
import mx.tienda.model.Categoria;
import mx.tienda.model.Producto;
import mx.tienda.repository.CategoriaRepository;
import mx.tienda.repository.ProductoRepository;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

@Service
public class CatalogoService {

    private final ProductoRepository productos;
    private final CategoriaRepository categorias;
    private final DescuentoCliente descuentos;

    public CatalogoService(ProductoRepository productos, CategoriaRepository categorias,
                           DescuentoCliente descuentos) {
        this.productos = productos;
        this.categorias = categorias;
        this.descuentos = descuentos;
    }

    @Transactional(readOnly = true)
    public List<ProductoResponse> listarProductos() {
        return convertir(productos.findAll(Sort.by("id")));
    }

    @Transactional(readOnly = true)
    public ProductoResponse buscarProducto(Long id) {
        Producto producto = productos.findById(id).orElseThrow(() ->
                new ResponseStatusException(HttpStatus.NOT_FOUND, "Producto no encontrado"));
        return convertir(List.of(producto)).get(0);
    }

    @Transactional(readOnly = true)
    public List<CategoriaResponse> listarCategorias() {
        return categorias.findAll(Sort.by("id")).stream()
                .map(c -> new CategoriaResponse(c.getId(), c.getNombre(), convertir(c.getProductos())))
                .toList();
    }

    @Transactional(readOnly = true)
    public List<ProductoResponse> productosDeCategoria(Long categoriaId) {
        Categoria categoria = categorias.findById(categoriaId).orElseThrow(() ->
                new ResponseStatusException(HttpStatus.NOT_FOUND, "Categoria no encontrada"));
        return convertir(categoria.getProductos());
    }

    @Transactional
    public ProductoResponse crear(ProductoRequest datos) {
        Categoria categoria = categorias.findById(datos.categoriaId()).orElseThrow(() ->
                new ResponseStatusException(HttpStatus.BAD_REQUEST, "La categoria no existe"));
        Producto nuevo = productos.save(
                new Producto(datos.nombre().trim(), datos.precio(), categoria));
        return convertir(List.of(nuevo)).get(0);
    }

    // Convierte entidades a DTO y les agrega el descuento del auxiliar.
    // Si el auxiliar falla una vez, ya no se le insiste en esta respuesta,
    // para no esperar el tiempo limite por cada producto.
    private List<ProductoResponse> convertir(List<Producto> lista) {
        List<ProductoResponse> resultado = new ArrayList<>();
        boolean auxiliarDisponible = true;
        for (Producto p : lista) {
            DescuentoCliente.Descuento d = null;
            if (auxiliarDisponible) {
                d = descuentos.consultar(p.getPrecio(), p.getCategoria().getNombre());
                auxiliarDisponible = d != null;
            }
            resultado.add(new ProductoResponse(
                    p.getId(), p.getNombre(), p.getPrecio(),
                    p.getCategoria().getId(), p.getCategoria().getNombre(),
                    d == null ? null : d.porcentaje(),
                    d == null ? null : d.precioFinal()));
        }
        return resultado;
    }
}
