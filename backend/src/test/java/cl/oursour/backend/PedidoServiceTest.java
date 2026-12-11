package cl.oursour.backend;

import cl.oursour.backend.dto.PedidoRequest;
import cl.oursour.backend.dto.PedidoResponse;
import cl.oursour.backend.exception.NegocioException;
import cl.oursour.backend.model.Pedido;
import cl.oursour.backend.model.Producto;
import cl.oursour.backend.model.Usuario;
import cl.oursour.backend.repository.PedidoRepository;
import cl.oursour.backend.repository.ProductoRepository;
import cl.oursour.backend.repository.UsuarioRepository;
import cl.oursour.backend.service.PedidoService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

// Pruebas unitarias del servicio de pedidos con Mockito (no necesita MySQL encendido)
@ExtendWith(MockitoExtension.class)
class PedidoServiceTest {

    @Mock PedidoRepository pedidoRepository;
    @Mock ProductoRepository productoRepository;
    @Mock UsuarioRepository usuarioRepository;
    @InjectMocks PedidoService pedidoService;

    Usuario cliente;
    Producto pisco;

    @BeforeEach
    void preparar() {
        cliente = new Usuario("12.345.678-5", "Cliente Demo", "cliente@oursour.cl", "x", "cliente");
        cliente.setId(2L);
        pisco = new Producto("Pisco 35°", "Pisco chileno · 750 ml", 6990, 5);
        pisco.setId(1L);
    }

    private PedidoRequest carrito(int cantidad) {
        return new PedidoRequest(List.of(new PedidoRequest.Item(1L, cantidad)));
    }

    @Test
    void crearPedido_calculaTotal_yDescuentaStock() {
        when(usuarioRepository.findByMail("cliente@oursour.cl")).thenReturn(Optional.of(cliente));
        when(productoRepository.findById(1L)).thenReturn(Optional.of(pisco));
        when(pedidoRepository.save(any(Pedido.class))).thenAnswer(inv -> {
            Pedido p = inv.getArgument(0);
            p.setId(10L);
            return p;
        });

        PedidoResponse respuesta = pedidoService.crear("cliente@oursour.cl", carrito(2));

        assertEquals(13980, respuesta.total());         // 2 x 6990
        assertEquals(3, pisco.getStock());             // 5 - 2
        assertEquals("Solicitado", respuesta.estado());
        assertEquals(1, respuesta.detalles().size());
    }

    @Test
    void crearPedido_sinStock_lanzaError_yNoGuarda() {
        when(usuarioRepository.findByMail("cliente@oursour.cl")).thenReturn(Optional.of(cliente));
        when(productoRepository.findById(1L)).thenReturn(Optional.of(pisco));

        NegocioException error = assertThrows(NegocioException.class,
                () -> pedidoService.crear("cliente@oursour.cl", carrito(9)));

        assertTrue(error.getMessage().contains("Stock insuficiente"));
        verify(pedidoRepository, never()).save(any());
    }

    @Test
    void cambiarEstado_invalido_lanzaError() {
        assertThrows(NegocioException.class, () -> pedidoService.cambiarEstado(1L, "Perdido"));
    }
}
