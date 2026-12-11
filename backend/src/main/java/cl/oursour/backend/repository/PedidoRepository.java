package cl.oursour.backend.repository;

import cl.oursour.backend.model.Pedido;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface PedidoRepository extends JpaRepository<Pedido, Long> {

    // Historial del cliente, del más nuevo al más antiguo
    List<Pedido> findByUsuarioMailOrderByIdDesc(String mail);

    List<Pedido> findAllByOrderByIdDesc();
}
