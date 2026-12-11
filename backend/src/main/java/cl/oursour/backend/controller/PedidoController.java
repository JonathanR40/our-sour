package cl.oursour.backend.controller;

import cl.oursour.backend.dto.EstadoRequest;
import cl.oursour.backend.dto.PedidoRequest;
import cl.oursour.backend.dto.PedidoResponse;
import cl.oursour.backend.service.PedidoService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/pedidos")
public class PedidoController {

    private final PedidoService pedidoService;

    public PedidoController(PedidoService pedidoService) {
        this.pedidoService = pedidoService;
    }

    // CLIENTE: confirma el carrito -> 201 Created con el pedido y su detalle
    @PostMapping
    public ResponseEntity<PedidoResponse> crear(Authentication auth, @Valid @RequestBody PedidoRequest req) {
        return ResponseEntity.status(HttpStatus.CREATED).body(pedidoService.crear(auth.getName(), req));
    }

    // Historial del usuario del token (pantalla Perfil)
    @GetMapping("/mis-pedidos")
    public List<PedidoResponse> misPedidos(Authentication auth) {
        return pedidoService.misPedidos(auth.getName());
    }

    @GetMapping("/{id}")
    public PedidoResponse obtener(@PathVariable Long id, Authentication auth) {
        boolean esAdmin = auth.getAuthorities().stream().anyMatch(a -> a.getAuthority().equals("ROLE_ADMIN"));
        return pedidoService.obtener(id, auth.getName(), esAdmin);
    }

    // ADMIN: todos los pedidos
    @GetMapping
    public List<PedidoResponse> listarTodos() {
        return pedidoService.listarTodos();
    }

    // ADMIN: {"estado":"En preparación"}
    @PutMapping("/{id}/estado")
    public PedidoResponse cambiarEstado(@PathVariable Long id, @Valid @RequestBody EstadoRequest req) {
        return pedidoService.cambiarEstado(id, req.estado());
    }
}
