package pe.edu.unsch.atenciones.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import pe.edu.unsch.atenciones.model.Paciente;

import java.util.Optional;

public interface PacienteRepository extends JpaRepository<Paciente, Long> {
    Optional<Paciente> findByPersonaId(Long personaId);
}
