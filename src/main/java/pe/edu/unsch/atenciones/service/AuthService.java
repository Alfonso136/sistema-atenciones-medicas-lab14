package pe.edu.unsch.atenciones.service;

import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Service;
import pe.edu.unsch.atenciones.dto.LoginRequest;
import pe.edu.unsch.atenciones.dto.LoginResponse;
import pe.edu.unsch.atenciones.security.AuthenticatedUser;
import pe.edu.unsch.atenciones.security.JwtService;

@Service
public class AuthService {

    private final AuthenticationManager authenticationManager;
    private final JwtService jwtService;

    public AuthService(AuthenticationManager authenticationManager, JwtService jwtService) {
        this.authenticationManager = authenticationManager;
        this.jwtService = jwtService;
    }

    public LoginResponse login(LoginRequest request) {
        Authentication authentication = authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(request.usuario(), request.contrasena())
        );

        AuthenticatedUser user = (AuthenticatedUser) authentication.getPrincipal();
        String token = jwtService.generateToken(user);

        return new LoginResponse(
                token,
                "Bearer",
                user.getUsername(),
                user.getRol().name(),
                jwtService.getExpirationMs()
        );
    }
}
