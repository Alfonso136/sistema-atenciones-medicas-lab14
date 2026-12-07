package pe.edu.unsch.atenciones.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;
import pe.edu.unsch.atenciones.model.EstadoAtencion;

import java.time.LocalDateTime;

public record AtencionCreateRequest(
        @NotNull(message = "La fecha de la atención es obligatoria")
        LocalDateTime fecha,

        @NotBlank(message = "El motivo de la atención es obligatorio")
        @Size(min = 5, max = 500, message = "El motivo debe tener entre 5 y 500 caracteres")
        String motivo,

        @NotNull(message = "El ID del paciente es obligatorio")
        @Positive(message = "El ID del paciente debe ser positivo")
        Long pacienteId,

        @NotNull(message = "El ID del médico (empleado) es obligatorio")
        @Positive(message = "El ID del médico debe ser positivo")
        Long empleadoId,

        EstadoAtencion estado
) {
}
