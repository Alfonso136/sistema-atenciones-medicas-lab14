package pe.edu.unsch.atenciones.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import pe.edu.unsch.atenciones.model.Especialidad;

import java.util.Optional;

public interface EspecialidadRepository extends JpaRepository<Especialidad, Long> {
    Optional<Especialidad> findByNombre(String nombre);
}
