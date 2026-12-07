package pe.edu.unsch.atenciones.repository;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import pe.edu.unsch.atenciones.model.Atencion;
import pe.edu.unsch.atenciones.model.EstadoAtencion;

import java.time.LocalDateTime;
import java.util.List;

public interface AtencionRepository extends JpaRepository<Atencion, Long> {

    Page<Atencion> findByPacienteId(Long pacienteId, Pageable pageable);

    @Query("""
            SELECT a FROM Atencion a
            JOIN FETCH a.paciente p
            JOIN FETCH p.persona
            JOIN FETCH a.empleado e
            JOIN FETCH e.persona
            WHERE (:empleadoId IS NULL OR e.id = :empleadoId)
              AND (:fechaInicio IS NULL OR a.fecha >= :fechaInicio)
              AND (:fechaFin IS NULL OR a.fecha <= :fechaFin)
              AND (:estado IS NULL OR a.estado = :estado)
            ORDER BY a.fecha DESC
            """)
    List<Atencion> buscarPorFiltros(
            @Param("empleadoId") Long empleadoId,
            @Param("fechaInicio") LocalDateTime fechaInicio,
            @Param("fechaFin") LocalDateTime fechaFin,
            @Param("estado") EstadoAtencion estado
    );
}
