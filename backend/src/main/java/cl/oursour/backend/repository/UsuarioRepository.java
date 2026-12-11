package cl.oursour.backend.repository;

import cl.oursour.backend.model.Usuario;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

// JpaRepository ya trae save, findAll, findById, deleteById...
// Spring arma la consulta SQL a partir del nombre del método.
public interface UsuarioRepository extends JpaRepository<Usuario, Long> {

    Optional<Usuario> findByMail(String mail);   // SELECT * FROM usuario WHERE mail = ?

    boolean existsByMail(String mail);
}
