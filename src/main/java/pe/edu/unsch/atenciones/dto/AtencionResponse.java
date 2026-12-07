package pe.edu.unsch.atenciones.dto;

import pe.edu.unsch.atenciones.model.EstadoAtencion;

import java.time.LocalDateTime;
import java.util.List;

public record AtencionResponse(
        Long id,
        LocalDateTime fecha,
        String motivo,
        EstadoAtencion estado,
        Long pacienteId,
        String pacienteNombre,
        String pacienteEmail,
        Long empleadoId,
        String medicoNombre,
        List<String> especialidadesMedico
) {
}
