package pe.edu.unsch.atenciones.security;

import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;
import pe.edu.unsch.atenciones.model.Rol;

import java.util.Collection;
import java.util.List;

public class AuthenticatedUser implements UserDetails {

    private final Long usuarioId;
    private final Long personaId;
    private final String username;
    private final String password;
    private final Rol rol;
    private final boolean enabled;

    public AuthenticatedUser(Long usuarioId, Long personaId, String username, String password, Rol rol, boolean enabled) {
        this.usuarioId = usuarioId;
        this.personaId = personaId;
        this.username = username;
        this.password = password;
        this.rol = rol;
        this.enabled = enabled;
    }

    public Long getUsuarioId() {
        return usuarioId;
    }

    public Long getPersonaId() {
        return personaId;
    }

    public Rol getRol() {
        return rol;
    }

    @Override
    public Collection<? extends GrantedAuthority> getAuthorities() {
        return List.of(new SimpleGrantedAuthority("ROLE_" + rol.name()));
    }

    @Override
    public String getPassword() {
        return password;
    }

    @Override
    public String getUsername() {
        return username;
    }

    @Override
    public boolean isEnabled() {
        return enabled;
    }
}
