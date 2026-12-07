package pe.edu.unsch.atenciones.controller;

import jakarta.validation.Valid;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;
import pe.edu.unsch.atenciones.dto.AtencionCreateRequest;
import pe.edu.unsch.atenciones.dto.AtencionResponse;
import pe.edu.unsch.atenciones.dto.AtencionUpdateRequest;
import pe.edu.unsch.atenciones.dto.PageResponse;
import pe.edu.unsch.atenciones.model.EstadoAtencion;
import pe.edu.unsch.atenciones.security.AuthenticatedUser;
import pe.edu.unsch.atenciones.service.AtencionService;

import java.time.LocalDateTime;
import java.util.List;

@RestController
@RequestMapping("/api/atenciones")
public class AtencionController {

    private final AtencionService atencionService;

    public AtencionController(AtencionService atencionService) {
        this.atencionService = atencionService;
    }

    @GetMapping
    public ResponseEntity<PageResponse<AtencionResponse>> listarTodas(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(defaultValue = "fecha") String sortBy,
            @RequestParam(defaultValue = "desc") String direction
    ) {
        Sort sort = direction.equalsIgnoreCase("asc")
                ? Sort.by(sortBy).ascending()
                : Sort.by(sortBy).descending();
        Pageable pageable = PageRequest.of(page, size, sort);
        return ResponseEntity.ok(atencionService.listarPaginado(pageable));
    }

    @GetMapping("/mias")
    public ResponseEntity<PageResponse<AtencionResponse>> listarMias(
            @AuthenticationPrincipal AuthenticatedUser user,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size
    ) {
        Pageable pageable = PageRequest.of(page, size, Sort.by("fecha").descending());
        return ResponseEntity.ok(atencionService.listarPorPacienteAutenticado(user.getPersonaId(), pageable));
    }

    @GetMapping("/buscar")
    public ResponseEntity<List<AtencionResponse>> buscar(
            @RequestParam(required = false) Long empleadoId,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime fechaInicio,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime fechaFin,
            @RequestParam(required = false) EstadoAtencion estado
    ) {
        return ResponseEntity.ok(atencionService.buscarPorFiltros(empleadoId, fechaInicio, fechaFin, estado));
    }

    @PostMapping
    public ResponseEntity<AtencionResponse> crear(@Valid @RequestBody AtencionCreateRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(atencionService.crear(request));
    }

    @PutMapping("/{id}")
    public ResponseEntity<AtencionResponse> actualizar(
            @PathVariable Long id,
            @Valid @RequestBody AtencionUpdateRequest request
    ) {
        return ResponseEntity.ok(atencionService.actualizar(id, request));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> eliminar(@PathVariable Long id) {
        atencionService.eliminar(id);
        return ResponseEntity.noContent().build();
    }
}
