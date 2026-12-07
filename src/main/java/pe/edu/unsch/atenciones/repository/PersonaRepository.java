package pe.edu.unsch.atenciones.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import pe.edu.unsch.atenciones.model.Persona;

import java.util.Optional;

public interface PersonaRepository extends JpaRepository<Persona, Long> {
    Optional<Persona> findByEmail(String email);
}
