package cl.oursour.backend.service;

import cl.oursour.backend.dto.ProductoRequest;
import cl.oursour.backend.dto.ProductoResponse;
import cl.oursour.backend.exception.NegocioException;
import cl.oursour.backend.exception.RecursoNoEncontradoException;
import cl.oursour.backend.model.Producto;
import cl.oursour.backend.repository.ProductoRepository;
import cl.oursour.backend.repository.RecetaRepository;
import cl.oursour.backend.util.Validaciones;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class ProductoService {

    private final ProductoRepository productoRepository;
    private final RecetaRepository recetaRepository;

    public ProductoService(ProductoRepository productoRepository, RecetaRepository recetaRepository) {
        this.productoRepository = productoRepository;
        this.recetaRepository = recetaRepository;
    }

    public List<ProductoResponse> listar() {
        return productoRepository.findAllByOrderByNombreAsc().stream().map(ProductoResponse::desde).toList();
    }

    public ProductoResponse obtener(Long id) {
        return ProductoResponse.desde(buscar(id));
    }

    // El QR de cada botella dice "OURSOUR-P-<id>". Si no es de Our Sour: 404
    public ProductoResponse obtenerPorQr(String codigo) {
        Long id = Validaciones.idDesdeQr(codigo);
        if (id == null) {
            throw new RecursoNoEncontradoException("El código no es de un producto Our Sour");
        }
        return ProductoResponse.desde(buscar(id));
    }

    public ProductoResponse crear(ProductoRequest req) {
        Producto p = new Producto(req.nombre().trim(), limpiar(req.descripcion()), req.precio(), req.stock());
        return ProductoResponse.desde(productoRepository.save(p));
    }

    public ProductoResponse actualizar(Long id, ProductoRequest req) {
        Producto p = buscar(id);
        p.setNombre(req.nombre().trim());
        p.setDescripcion(limpiar(req.descripcion()));
        p.setPrecio(req.precio());
        p.setStock(req.stock());
        return ProductoResponse.desde(productoRepository.save(p));
    }

    public void eliminar(Long id) {
        Producto p = buscar(id);
        if (recetaRepository.existsByProductoId(id)) {
            throw new NegocioException("No se puede eliminar: hay recetas que usan " + p.getNombre());
        }
        productoRepository.delete(p);
    }

    private Producto buscar(Long id) {
        return productoRepository.findById(id)
                .orElseThrow(() -> new RecursoNoEncontradoException("Producto no encontrado"));
    }

    private String limpiar(String texto) {
        return texto == null ? "" : texto.trim();
    }
}
