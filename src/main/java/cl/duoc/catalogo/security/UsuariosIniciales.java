package cl.duoc.catalogo.security;

import cl.duoc.catalogo.model.Usuario;
import cl.duoc.catalogo.repository.RepositorioUsuarios;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

@Component
public class UsuariosIniciales implements CommandLineRunner {
    private final RepositorioUsuarios usuarios;
    private final PasswordEncoder encoder;

    public UsuariosIniciales(RepositorioUsuarios usuarios, PasswordEncoder encoder) {
        this.usuarios = usuarios;
        this.encoder = encoder;
    }

    @Override
    public void run(String... args) {
        crear("Administrador", "admin@gourmet.cl", "admin123", "ADMIN");
        crear("Vendedor", "vendedor@gourmet.cl", "vendedor123", "VENDEDOR");
    }

    private void crear(String nombre, String email, String password, String rol) {
        if (usuarios.existsByEmail(email)) {
            return;
        }
        Usuario u = new Usuario();
        u.setNombre(nombre);
        u.setEmail(email);
        u.setPasswordHash(encoder.encode(password));
        u.setRol(rol);
        usuarios.save(u);
    }
}