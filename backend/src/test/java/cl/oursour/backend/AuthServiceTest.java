package cl.oursour.backend;

import cl.oursour.backend.dto.AuthResponse;
import cl.oursour.backend.dto.LoginRequest;
import cl.oursour.backend.dto.RegistroRequest;
import cl.oursour.backend.exception.CredencialesInvalidasException;
import cl.oursour.backend.exception.NegocioException;
import cl.oursour.backend.model.Usuario;
import cl.oursour.backend.repository.UsuarioRepository;
import cl.oursour.backend.security.JwtService;
import cl.oursour.backend.service.AuthService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

// Registro, login, BCrypt y JWT (sin MySQL)
class AuthServiceTest {

    UsuarioRepository usuarioRepository;
    PasswordEncoder encoder;
    JwtService jwtService;
    AuthService authService;

    @BeforeEach
    void preparar() {
        usuarioRepository = mock(UsuarioRepository.class);
        encoder = new BCryptPasswordEncoder();
        jwtService = new JwtService("T3VyU291ckJhY2tlbmQyMDI2Q2xhdmVTZWNyZXRhUGFyYUpXVERTWTExMDU=", 60000);
        authService = new AuthService(usuarioRepository, encoder, jwtService);
    }

    @Test
    void registro_guardaClaveCifrada_yEntregaToken() {
        when(usuarioRepository.existsByMail("ana@mail.cl")).thenReturn(false);
        when(usuarioRepository.save(any(Usuario.class))).thenAnswer(inv -> inv.getArgument(0));

        AuthResponse r = authService.registrar(new RegistroRequest("123456785", "Ana Pérez", "ANA@mail.cl", "1234"));

        assertEquals("12.345.678-5", r.usuario().rut());
        assertEquals("cliente", r.usuario().rol());
        assertNotNull(jwtService.leerToken(r.token()));
        verify(usuarioRepository).save(argThat(u -> u.getPass().startsWith("$2") && encoder.matches("1234", u.getPass())));
    }

    @Test
    void registro_rutInvalido_lanzaError() {
        assertThrows(NegocioException.class,
                () -> authService.registrar(new RegistroRequest("12.345.678-9", "Ana", "ana@mail.cl", "1234")));
    }

    @Test
    void login_claveIncorrecta_lanza401() {
        Usuario u = new Usuario("11.111.111-1", "Admin", "admin@oursour.cl", encoder.encode("admin"), "admin");
        when(usuarioRepository.findByMail("admin@oursour.cl")).thenReturn(Optional.of(u));

        assertThrows(CredencialesInvalidasException.class,
                () -> authService.login(new LoginRequest("admin@oursour.cl", "mala")));
        assertEquals("admin", jwtService.leerToken(authService.login(new LoginRequest("admin@oursour.cl", "admin")).token())
                .get("rol", String.class));
    }

    @Test
    void tokenAlterado_esRechazado() {
        String token = jwtService.generarToken("admin@oursour.cl", "admin");
        assertNull(jwtService.leerToken(token + "x"));
    }
}
