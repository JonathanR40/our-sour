package cl.oursour.backend.dto;

import cl.oursour.backend.model.Usuario;

// Lo que se devuelve de un usuario. Nunca se envía la contraseña.
public record UsuarioResponse(Long id, String rut, String nombre, String mail, String rol) {

    public static UsuarioResponse desde(Usuario u) {
        return new UsuarioResponse(u.getId(), u.getRut(), u.getNombre(), u.getMail(), u.getRol());
    }
}
