package cl.duoc.catalogo.service;

import cl.duoc.catalogo.model.Usuario;
import cl.duoc.catalogo.repository.RepositorioUsuarios;
import cl.duoc.catalogo.security.JwtService;
import io.jsonwebtoken.Claims;
import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;
import org.springframework.web.server.ResponseStatusException;

@Service
public class AuthService {
    public record RegistroRequest(String nombre, String email, String password) {}
    public record LoginRequest(String email, String password) {}
    public record AuthResponse(String token, String nombre, String email, String rol) {}

    private final RepositorioUsuarios usuarios;
    private final PasswordEncoder encoder;
    private final JwtService jwt;

    public AuthService(RepositorioUsuarios usuarios, PasswordEncoder encoder, JwtService jwt) {
        this.usuarios = usuarios;
        this.encoder = encoder;
        this.jwt = jwt;
    }

    public AuthResponse registrar(RegistroRequest datos) {
        if (!StringUtils.hasText(datos.nombre()) || !StringUtils.hasText(datos.email())
                || datos.password() == null || datos.password().length() < 6) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST,
                    "Indica nombre, correo y una contraseña de al menos 6 caracteres.");
        }
        String email = datos.email().trim().toLowerCase();
        if (usuarios.existsByEmail(email)) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Ese correo ya está registrado.");
        }
        Usuario usuario = new Usuario();
        usuario.setNombre(datos.nombre().trim());
        usuario.setEmail(email);
        usuario.setPasswordHash(encoder.encode(datos.password()));
        // El registro público siempre crea clientes: nadie se asigna un rol a sí mismo.
        usuario.setRol("CLIENTE");
        usuarios.save(usuario);
        return respuesta(usuario);
    }

    public AuthResponse iniciarSesion(LoginRequest datos) {
        String email = datos.email() == null ? "" : datos.email().trim().toLowerCase();
        Usuario usuario = usuarios.findByEmail(email)
                .filter(u -> datos.password() != null
                        && encoder.matches(datos.password(), u.getPasswordHash()))
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.UNAUTHORIZED, "Correo o contraseña incorrectos."));
        return respuesta(usuario);
    }

    // Entrega un token nuevo a partir de uno que todavía es válido.
    public AuthResponse renovar(String token) {
        Claims datos = jwt.leer(token);
        long inicio = jwt.inicioSesion(datos);
        if (!jwt.puedeRenovar(inicio)) {
            throw new ResponseStatusException(HttpStatus.UNAUTHORIZED,
                    "La sesión llegó a su duración máxima. Inicia sesión otra vez.");
        }
        // Se vuelve a leer la cuenta: si se eliminó o cambió de rol, se respeta.
        Usuario usuario = usuarios.findByEmail(datos.getSubject())
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.UNAUTHORIZED, "La cuenta ya no existe."));
        return new AuthResponse(jwt.generar(usuario, inicio),
                usuario.getNombre(), usuario.getEmail(), usuario.getRol());
    }

    private AuthResponse respuesta(Usuario u) {
        return new AuthResponse(jwt.generar(u), u.getNombre(), u.getEmail(), u.getRol());
    }
}