package cl.oursour.backend.repository;

import cl.oursour.backend.model.Receta;
import org.springframework.data.jpa.repository.JpaRepository;

public interface RecetaRepository extends JpaRepository<Receta, Long> {

    // ¿Alguna receta usa este producto? (no se puede eliminar un producto en uso)
    boolean existsByProductoId(Long productoId);
}
