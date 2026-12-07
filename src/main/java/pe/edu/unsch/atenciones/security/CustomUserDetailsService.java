package pe.edu.unsch.atenciones.security;

import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import pe.edu.unsch.atenciones.model.Empleado;
import pe.edu.unsch.atenciones.model.Paciente;
import pe.edu.unsch.atenciones.model.Rol;
import pe.edu.unsch.atenciones.model.Usuario;
import pe.edu.unsch.atenciones.repository.EmpleadoRepository;
import pe.edu.unsch.atenciones.repository.PacienteRepository;
import pe.edu.unsch.atenciones.repository.UsuarioRepository;

import java.util.Optional;

@Service
public class CustomUserDetailsService implements UserDetailsService {

    private final UsuarioRepository usuarioRepository;
    private final EmpleadoRepository empleadoRepository;
    private final PacienteRepository pacienteRepository;

    public CustomUserDetailsService(
            UsuarioRepository usuarioRepository,
            EmpleadoRepository empleadoRepository,
            PacienteRepository pacienteRepository
    ) {
        this.usuarioRepository = usuarioRepository;
        this.empleadoRepository = empleadoRepository;
        this.pacienteRepository = pacienteRepository;
    }

    @Override
    @Transactional(readOnly = true)
    public UserDetails loadUserByUsername(String username) throws UsernameNotFoundException {
        Usuario usuario = usuarioRepository.findByUsuarioWithPersona(username)
                .orElseThrow(() -> new UsernameNotFoundException("Usuario no encontrado: " + username));

        Long personaId = usuario.getPersona().getId();
        boolean personaActiva = Boolean.TRUE.equals(usuario.getPersona().getEstado());

        Optional<Empleado> empleadoOpt = empleadoRepository.findByPersonaId(personaId);
        if (empleadoOpt.isPresent()) {
            Empleado emp = empleadoOpt.get();
            boolean activo = personaActiva && Boolean.TRUE.equals(emp.getEstado());
            return new AuthenticatedUser(
                    usuario.getId(),
                    personaId,
                    usuario.getUsuario(),
                    usuario.getContrasena(),
                    emp.getRol(),
                    activo
            );
        }

        Optional<Paciente> pacienteOpt = pacienteRepository.findByPersonaId(personaId);
        if (pacienteOpt.isPresent()) {
            Paciente pac = pacienteOpt.get();
            boolean activo = personaActiva && Boolean.TRUE.equals(pac.getEstado());
            return new AuthenticatedUser(
                    usuario.getId(),
                    personaId,
                    usuario.getUsuario(),
                    usuario.getContrasena(),
                    Rol.PACIENTE,
                    activo
            );
        }

        throw new UsernameNotFoundException("El usuario no posee un rol asignado (Empleado o Paciente): " + username);
    }
}
