package pe.edu.unsch.atenciones.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import pe.edu.unsch.atenciones.model.Empleado;

import java.util.Optional;

public interface EmpleadoRepository extends JpaRepository<Empleado, Long> {
    Optional<Empleado> findByPersonaId(Long personaId);
}
