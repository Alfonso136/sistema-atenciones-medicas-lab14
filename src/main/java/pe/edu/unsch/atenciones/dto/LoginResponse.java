package pe.edu.unsch.atenciones.dto;

public record LoginResponse(
        String token,
        String tipo,
        String usuario,
        String rol,
        long expiracionMs
) {
}
