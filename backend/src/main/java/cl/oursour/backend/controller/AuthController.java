package cl.oursour.backend.controller;

import cl.oursour.backend.dto.AuthResponse;
import cl.oursour.backend.dto.LoginRequest;
import cl.oursour.backend.dto.RegistroRequest;
import cl.oursour.backend.service.AuthService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

// Controller: recibe la petición HTTP, valida el JSON (@Valid) y llama al Service
@RestController
@RequestMapping("/api/auth")
public class AuthController {

    private final AuthService authService;

    public AuthController(AuthService authService) {
        this.authService = authService;
    }

    // POST /api/auth/registro -> 201 Created
    @PostMapping("/registro")
    public ResponseEntity<AuthResponse> registro(@Valid @RequestBody RegistroRequest req) {
        return ResponseEntity.status(HttpStatus.CREATED).body(authService.registrar(req));
    }

    // POST /api/auth/login -> 200 OK (o 401 si la clave es incorrecta)
    @PostMapping("/login")
    public AuthResponse login(@Valid @RequestBody LoginRequest req) {
        return authService.login(req);
    }
}
