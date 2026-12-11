package cl.oursour.backend.service;

import cl.oursour.backend.dto.UsuarioResponse;
import cl.oursour.backend.exception.RecursoNoEncontradoException;
import cl.oursour.backend.repository.UsuarioRepository;
import org.springframework.stereotype.Service;

@Service
public class UsuarioService {

    private final UsuarioRepository usuarioRepository;

    public UsuarioService(UsuarioRepository usuarioRepository) {
        this.usuarioRepository = usuarioRepository;
    }

    // Datos del usuario dueño del token (pantalla Perfil)
    public UsuarioResponse obtenerPorMail(String mail) {
        return usuarioRepository.findByMail(mail)
                .map(UsuarioResponse::desde)
                .orElseThrow(() -> new RecursoNoEncontradoException("Usuario no encontrado"));
    }
}
