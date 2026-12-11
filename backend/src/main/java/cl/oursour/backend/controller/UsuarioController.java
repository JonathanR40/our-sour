package cl.oursour.backend.controller;

import cl.oursour.backend.dto.UsuarioResponse;
import cl.oursour.backend.service.UsuarioService;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/usuarios")
public class UsuarioController {

    private final UsuarioService usuarioService;

    public UsuarioController(UsuarioService usuarioService) {
        this.usuarioService = usuarioService;
    }

    // GET /api/usuarios/me (con token). auth.getName() = el correo que venía en el token
    @GetMapping("/me")
    public UsuarioResponse yo(Authentication auth) {
        return usuarioService.obtenerPorMail(auth.getName());
    }
}
