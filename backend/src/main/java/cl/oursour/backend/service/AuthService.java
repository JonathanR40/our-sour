package cl.oursour.backend.service;

import cl.oursour.backend.dto.AuthResponse;
import cl.oursour.backend.dto.LoginRequest;
import cl.oursour.backend.dto.RegistroRequest;
import cl.oursour.backend.dto.UsuarioResponse;
import cl.oursour.backend.exception.CredencialesInvalidasException;
import cl.oursour.backend.exception.NegocioException;
import cl.oursour.backend.model.Usuario;
import cl.oursour.backend.repository.UsuarioRepository;
import cl.oursour.backend.security.JwtService;
import cl.oursour.backend.util.Validaciones;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

// Registro e inicio de sesión. Ambos devuelven el token JWT.
@Service
public class AuthService {

    private final UsuarioRepository usuarioRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtService jwtService;

    public AuthService(UsuarioRepository usuarioRepository, PasswordEncoder passwordEncoder, JwtService jwtService) {
        this.usuarioRepository = usuarioRepository;
        this.passwordEncoder = passwordEncoder;
        this.jwtService = jwtService;
    }

    // Registro de clientes (el administrador se crea en DatosIniciales)
    public AuthResponse registrar(RegistroRequest req) {
        if (!Validaciones.rutValido(req.rut())) {
            throw new NegocioException("RUT inválido (ej: 12.345.678-5)");
        }
        String mail = req.mail().trim().toLowerCase();
        if (usuarioRepository.existsByMail(mail)) {
            throw new NegocioException("Ya existe una cuenta con ese correo");
        }
        Usuario usuario = new Usuario(Validaciones.formatearRut(req.rut()), req.nombre().trim(), mail,
                passwordEncoder.encode(req.pass()), "cliente");
        usuarioRepository.save(usuario);
        System.out.println("JR: usuario registrado " + mail);
        return respuesta(usuario);
    }

    public AuthResponse login(LoginRequest req) {
        String mail = req.mail().trim().toLowerCase();
        Usuario usuario = usuarioRepository.findByMail(mail).orElse(null);
        // matches compara lo que escribió el usuario con el hash BCrypt guardado
        if (usuario == null || !passwordEncoder.matches(req.pass(), usuario.getPass())) {
            throw new CredencialesInvalidasException("Correo o contraseña incorrectos");
        }
        System.out.println("JR: login OK " + mail);
        return respuesta(usuario);
    }

    private AuthResponse respuesta(Usuario u) {
        String token = jwtService.generarToken(u.getMail(), u.getRol());
        return new AuthResponse(token, UsuarioResponse.desde(u));
    }
}
