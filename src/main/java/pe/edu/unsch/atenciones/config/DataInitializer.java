package pe.edu.unsch.atenciones.config;

import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.crypto.password.PasswordEncoder;
import pe.edu.unsch.atenciones.model.*;
import pe.edu.unsch.atenciones.repository.*;

import java.time.LocalDateTime;
import java.util.Set;

@Configuration
public class DataInitializer {

    @Bean
    CommandLineRunner seedDatabase(
            PersonaRepository personaRepository,
            UsuarioRepository usuarioRepository,
            PacienteRepository pacienteRepository,
            EmpleadoRepository empleadoRepository,
            EspecialidadRepository especialidadRepository,
            AtencionRepository atencionRepository,
            PasswordEncoder passwordEncoder
    ) {
        return args -> {
            if (personaRepository.count() > 0) {
                return;
            }

            // Especialidades médicas
            Especialidad medicinaGeneral = especialidadRepository.save(new Especialidad("Medicina General", true));
            Especialidad cardiologia = especialidadRepository.save(new Especialidad("Cardiología", true));
            Especialidad pediatria = especialidadRepository.save(new Especialidad("Pediatría", true));

            // Personas
            Persona pAdmin = personaRepository.save(new Persona("Carlos Mendoza Quispe", "admin@clinicaunsch.pe", true));
            Persona pMedico1 = personaRepository.save(new Persona("Dra. Elena Vargas Huamán", "elena.vargas@clinicaunsch.pe", true));
            Persona pMedico2 = personaRepository.save(new Persona("Dr. Marco Rojas Paredes", "marco.rojas@clinicaunsch.pe", true));
            Persona pPaciente1 = personaRepository.save(new Persona("Lucía Torres Flores", "lucia.torres@correo.pe", true));
            Persona pPaciente2 = personaRepository.save(new Persona("Mateo Salazar Gómez", "mateo.salazar@correo.pe", true));

            // Usuarios (contraseñas cifradas con BCrypt)
            usuarioRepository.save(new Usuario("admin", passwordEncoder.encode("Admin123*"), pAdmin));
            usuarioRepository.save(new Usuario("medico1", passwordEncoder.encode("Medico123*"), pMedico1));
            usuarioRepository.save(new Usuario("medico2", passwordEncoder.encode("Medico123*"), pMedico2));
            usuarioRepository.save(new Usuario("paciente1", passwordEncoder.encode("Paciente123*"), pPaciente1));
            usuarioRepository.save(new Usuario("paciente2", passwordEncoder.encode("Paciente123*"), pPaciente2));

            // Empleados (ADMIN y MEDICOS con relación N:M a Especialidad)
            empleadoRepository.save(new Empleado(pAdmin, Rol.ADMIN, true));

            Empleado medico1 = new Empleado(pMedico1, Rol.MEDICO, true);
            medico1.setEspecialidades(Set.of(medicinaGeneral, cardiologia));
            medico1 = empleadoRepository.save(medico1);

            Empleado medico2 = new Empleado(pMedico2, Rol.MEDICO, true);
            medico2.setEspecialidades(Set.of(pediatria, medicinaGeneral));
            medico2 = empleadoRepository.save(medico2);

            // Pacientes
            Paciente paciente1 = pacienteRepository.save(new Paciente(pPaciente1, true));
            Paciente paciente2 = pacienteRepository.save(new Paciente(pPaciente2, true));

            // Atenciones iniciales
            atencionRepository.save(new Atencion(
                    LocalDateTime.of(2026, 12, 5, 9, 30),
                    "Control preventivo de presión arterial y evaluación electrocardiográfica",
                    paciente1,
                    medico1,
                    EstadoAtencion.ATENDIDA
            ));
            atencionRepository.save(new Atencion(
                    LocalDateTime.of(2026, 12, 7, 11, 0),
                    "Consulta por cefalea persistente y revisión de análisis clínicos",
                    paciente1,
                    medico1,
                    EstadoAtencion.PROGRAMADA
            ));
            atencionRepository.save(new Atencion(
                    LocalDateTime.of(2026, 12, 8, 15, 30),
                    "Evaluación general y seguimiento de tratamiento respiratorio",
                    paciente2,
                    medico2,
                    EstadoAtencion.PROGRAMADA
            ));
        };
    }
}
