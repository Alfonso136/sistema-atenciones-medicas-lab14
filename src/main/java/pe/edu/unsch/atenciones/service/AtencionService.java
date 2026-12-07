package pe.edu.unsch.atenciones.service;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import pe.edu.unsch.atenciones.dto.AtencionCreateRequest;
import pe.edu.unsch.atenciones.dto.AtencionResponse;
import pe.edu.unsch.atenciones.dto.AtencionUpdateRequest;
import pe.edu.unsch.atenciones.dto.PageResponse;
import pe.edu.unsch.atenciones.exception.BusinessException;
import pe.edu.unsch.atenciones.exception.ResourceNotFoundException;
import pe.edu.unsch.atenciones.model.Atencion;
import pe.edu.unsch.atenciones.model.Empleado;
import pe.edu.unsch.atenciones.model.Especialidad;
import pe.edu.unsch.atenciones.model.EstadoAtencion;
import pe.edu.unsch.atenciones.model.Paciente;
import pe.edu.unsch.atenciones.model.Rol;
import pe.edu.unsch.atenciones.repository.AtencionRepository;
import pe.edu.unsch.atenciones.repository.EmpleadoRepository;
import pe.edu.unsch.atenciones.repository.PacienteRepository;

import java.time.LocalDateTime;
import java.util.List;

@Service
public class AtencionService {

    private final AtencionRepository atencionRepository;
    private final PacienteRepository pacienteRepository;
    private final EmpleadoRepository empleadoRepository;

    public AtencionService(
            AtencionRepository atencionRepository,
            PacienteRepository pacienteRepository,
            EmpleadoRepository empleadoRepository
    ) {
        this.atencionRepository = atencionRepository;
        this.pacienteRepository = pacienteRepository;
        this.empleadoRepository = empleadoRepository;
    }

    @Transactional(readOnly = true)
    public PageResponse<AtencionResponse> listarPaginado(Pageable pageable) {
        Page<Atencion> page = atencionRepository.findAll(pageable);
        List<AtencionResponse> items = page.getContent().stream()
                .map(this::toResponse)
                .toList();
        return new PageResponse<>(
                items,
                page.getNumber(),
                page.getSize(),
                page.getTotalElements(),
                page.getTotalPages(),
                page.isLast()
        );
    }

    @Transactional(readOnly = true)
    public PageResponse<AtencionResponse> listarPorPacienteAutenticado(Long personaId, Pageable pageable) {
        Paciente paciente = pacienteRepository.findByPersonaId(personaId)
                .orElseThrow(() -> new ResourceNotFoundException("No se encontró un paciente asociado al usuario autenticado"));
        Page<Atencion> page = atencionRepository.findByPacienteId(paciente.getId(), pageable);
        List<AtencionResponse> items = page.getContent().stream()
                .map(this::toResponse)
                .toList();
        return new PageResponse<>(
                items,
                page.getNumber(),
                page.getSize(),
                page.getTotalElements(),
                page.getTotalPages(),
                page.isLast()
        );
    }

    @Transactional(readOnly = true)
    public List<AtencionResponse> buscarPorFiltros(
            Long empleadoId,
            LocalDateTime fechaInicio,
            LocalDateTime fechaFin,
            EstadoAtencion estado
    ) {
        if (fechaInicio != null && fechaFin != null && fechaInicio.isAfter(fechaFin)) {
            throw new BusinessException("La fecha de inicio no puede ser posterior a la fecha de fin");
        }
        return atencionRepository.buscarPorFiltros(empleadoId, fechaInicio, fechaFin, estado)
                .stream()
                .map(this::toResponse)
                .toList();
    }

    @Transactional
    public AtencionResponse crear(AtencionCreateRequest request) {
        Paciente paciente = pacienteRepository.findById(request.pacienteId())
                .orElseThrow(() -> new ResourceNotFoundException("Paciente no encontrado con id: " + request.pacienteId()));
        if (!Boolean.TRUE.equals(paciente.getEstado())) {
            throw new BusinessException("El paciente seleccionado se encuentra inactivo");
        }

        Empleado medico = empleadoRepository.findById(request.empleadoId())
                .orElseThrow(() -> new ResourceNotFoundException("Empleado no encontrado con id: " + request.empleadoId()));
        if (medico.getRol() != Rol.MEDICO) {
            throw new BusinessException("El empleado asignado debe tener rol MEDICO");
        }
        if (!Boolean.TRUE.equals(medico.getEstado())) {
            throw new BusinessException("El médico seleccionado se encuentra inactivo");
        }

        EstadoAtencion estadoInicial = request.estado() != null ? request.estado() : EstadoAtencion.PROGRAMADA;
        Atencion nueva = new Atencion(request.fecha(), request.motivo().trim(), paciente, medico, estadoInicial);
        Atencion guardada = atencionRepository.save(nueva);
        return toResponse(guardada);
    }

    @Transactional
    public AtencionResponse actualizar(Long id, AtencionUpdateRequest request) {
        Atencion atencion = atencionRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Atención no encontrada con id: " + id));

        Empleado medico = empleadoRepository.findById(request.empleadoId())
                .orElseThrow(() -> new ResourceNotFoundException("Empleado no encontrado con id: " + request.empleadoId()));
        if (medico.getRol() != Rol.MEDICO) {
            throw new BusinessException("El empleado asignado debe tener rol MEDICO");
        }

        atencion.setFecha(request.fecha());
        atencion.setMotivo(request.motivo().trim());
        atencion.setEmpleado(medico);
        atencion.setEstado(request.estado());

        Atencion actualizada = atencionRepository.save(atencion);
        return toResponse(actualizada);
    }

    @Transactional
    public void eliminar(Long id) {
        if (!atencionRepository.existsById(id)) {
            throw new ResourceNotFoundException("Atención no encontrada con id: " + id);
        }
        atencionRepository.deleteById(id);
    }

    private AtencionResponse toResponse(Atencion atencion) {
        List<String> especialidades = atencion.getEmpleado().getEspecialidades().stream()
                .map(Especialidad::getNombre)
                .sorted()
                .toList();

        return new AtencionResponse(
                atencion.getId(),
                atencion.getFecha(),
                atencion.getMotivo(),
                atencion.getEstado(),
                atencion.getPaciente().getId(),
                atencion.getPaciente().getPersona().getNombre(),
                atencion.getPaciente().getPersona().getEmail(),
                atencion.getEmpleado().getId(),
                atencion.getEmpleado().getPersona().getNombre(),
                especialidades
        );
    }
}
