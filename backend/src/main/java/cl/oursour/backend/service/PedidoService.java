package cl.oursour.backend.service;

import cl.oursour.backend.dto.PedidoRequest;
import cl.oursour.backend.dto.PedidoResponse;
import cl.oursour.backend.exception.NegocioException;
import cl.oursour.backend.exception.RecursoNoEncontradoException;
import cl.oursour.backend.model.Pedido;
import cl.oursour.backend.model.PedidoDetalle;
import cl.oursour.backend.model.Producto;
import cl.oursour.backend.model.Usuario;
import cl.oursour.backend.repository.PedidoRepository;
import cl.oursour.backend.repository.ProductoRepository;
import cl.oursour.backend.repository.UsuarioRepository;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Set;

@Service
public class PedidoService {

    public static final Set<String> ESTADOS = Set.of("Solicitado", "En preparación", "Entregado");

    private final PedidoRepository pedidoRepository;
    private final ProductoRepository productoRepository;
    private final UsuarioRepository usuarioRepository;

    public PedidoService(PedidoRepository pedidoRepository, ProductoRepository productoRepository,
                         UsuarioRepository usuarioRepository) {
        this.pedidoRepository = pedidoRepository;
        this.productoRepository = productoRepository;
        this.usuarioRepository = usuarioRepository;
    }

    // @Transactional: o se guarda TODO (pedido, detalle y stock) o no se guarda nada
    @Transactional
    public PedidoResponse crear(String mail, PedidoRequest req) {
        Usuario usuario = usuarioRepository.findByMail(mail)
                .orElseThrow(() -> new RecursoNoEncontradoException("Usuario no encontrado"));

        Pedido pedido = new Pedido(usuario, "Solicitado", LocalDateTime.now());
        for (PedidoRequest.Item item : req.items()) {
            Producto producto = productoRepository.findById(item.productoId())
                    .orElseThrow(() -> new RecursoNoEncontradoException("Producto no encontrado"));
            // 1. Revisar stock
            if (producto.getStock() < item.cantidad()) {
                throw new NegocioException("Stock insuficiente de " + producto.getNombre());
            }
            // 2. Descontar stock (el precio lo pone el servidor, no la app)
            producto.setStock(producto.getStock() - item.cantidad());
            pedido.agregarDetalle(new PedidoDetalle(producto.getId(), producto.getNombre(),
                    item.cantidad(), producto.getPrecio()));
        }
        Pedido guardado = pedidoRepository.save(pedido);
        System.out.println("JR: pedido " + guardado.getId() + " creado por " + mail);
        return PedidoResponse.desde(guardado);
    }

    @Transactional(readOnly = true)
    public List<PedidoResponse> misPedidos(String mail) {
        return pedidoRepository.findByUsuarioMailOrderByIdDesc(mail).stream().map(PedidoResponse::desde).toList();
    }

    // Un cliente solo puede ver sus propios pedidos; el admin puede ver todos
    @Transactional(readOnly = true)
    public PedidoResponse obtener(Long id, String mail, boolean esAdmin) {
        Pedido pedido = buscar(id);
        if (!esAdmin && !pedido.getUsuario().getMail().equals(mail)) {
            throw new AccessDeniedException("No es tu pedido");
        }
        return PedidoResponse.desde(pedido);
    }

    @Transactional(readOnly = true)
    public List<PedidoResponse> listarTodos() {
        return pedidoRepository.findAllByOrderByIdDesc().stream().map(PedidoResponse::desde).toList();
    }

    @Transactional
    public PedidoResponse cambiarEstado(Long id, String estado) {
        if (!ESTADOS.contains(estado)) {
            throw new NegocioException("Estado no válido. Usa: Solicitado, En preparación o Entregado");
        }
        Pedido pedido = buscar(id);
        pedido.setEstado(estado);
        return PedidoResponse.desde(pedidoRepository.save(pedido));
    }

    private Pedido buscar(Long id) {
        return pedidoRepository.findById(id)
                .orElseThrow(() -> new RecursoNoEncontradoException("Pedido no encontrado"));
    }
}
