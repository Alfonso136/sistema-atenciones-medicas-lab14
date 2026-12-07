package pe.edu.unsch.atenciones.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import pe.edu.unsch.atenciones.model.Usuario;

import java.util.Optional;

public interface UsuarioRepository extends JpaRepository<Usuario, Long> {

    @Query("SELECT u FROM Usuario u JOIN FETCH u.persona WHERE u.usuario = :usuario")
    Optional<Usuario> findByUsuarioWithPersona(@Param("usuario") String usuario);

    Optional<Usuario> findByUsuario(String usuario);
}
