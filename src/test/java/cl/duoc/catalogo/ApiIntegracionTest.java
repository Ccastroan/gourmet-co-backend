package cl.duoc.catalogo;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.when;

import cl.duoc.catalogo.model.Usuario;
import cl.duoc.catalogo.repository.RepositorioUsuarios;
import cl.duoc.catalogo.security.JwtService;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.util.Optional;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.test.context.bean.override.mockito.MockitoBean;

// Prueba de integración: levanta la aplicación completa y llama a la API por HTTP.
// Se prueban juntos los controladores, la seguridad y el JWT.
// Solo el acceso a usuarios se simula, así no necesita MongoDB Atlas.
@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT,
        properties = "spring.mongodb.uri=mongodb://127.0.0.1:1/pruebas")
class ApiIntegracionTest {
    @Value("${local.server.port}")
    private int puerto;

    @MockitoBean
    private RepositorioUsuarios usuarios;

    @Autowired
    private JwtService jwt;

    @Autowired
    private PasswordEncoder encoder;

    private final HttpClient navegador = HttpClient.newHttpClient();

    private Usuario cuenta(String rol) {
        Usuario u = new Usuario();
        u.setNombre("Prueba");
        u.setEmail(rol.toLowerCase() + "@prueba.cl");
        u.setPasswordHash(encoder.encode("clave123"));
        u.setRol(rol);
        return u;
    }

    private HttpResponse<String> llamar(String metodo, String ruta, String token, String json)
            throws Exception {
        HttpRequest.Builder peticion = HttpRequest.newBuilder(
                        URI.create("http://localhost:" + puerto + ruta))
                .header("Content-Type", "application/json")
                .method(metodo, json == null
                        ? HttpRequest.BodyPublishers.noBody()
                        : HttpRequest.BodyPublishers.ofString(json));
        if (token != null) {
            peticion.header("Authorization", "Bearer " + token);
        }
        return navegador.send(peticion.build(), HttpResponse.BodyHandlers.ofString());
    }

    @Test
    void sinTokenNoSePuedeBorrar() throws Exception {
        assertEquals(401, llamar("DELETE", "/api/v1/productos/999", null, null).statusCode());
    }

    @Test
    void cadaRolRespetaSusPermisos() throws Exception {
        String cliente = jwt.generar(cuenta("CLIENTE"));
        String vendedor = jwt.generar(cuenta("VENDEDOR"));

        assertEquals(403, llamar("DELETE", "/api/v1/productos/999", cliente, null).statusCode());
        assertEquals(403, llamar("GET", "/api/v1/pedidos", cliente, null).statusCode());
        assertEquals(403, llamar("POST", "/api/v1/pedidos", vendedor, "{\"lineas\":[]}").statusCode());
        // El cliente sí llega al servicio, que rechaza el pedido vacío.
        assertEquals(400, llamar("POST", "/api/v1/pedidos", cliente, "{\"lineas\":[]}").statusCode());
    }

    @Test
    void elLoginEntregaTokenSoloConLaClaveCorrecta() throws Exception {
        Usuario cliente = cuenta("CLIENTE");
        when(usuarios.findByEmail("cliente@prueba.cl")).thenReturn(Optional.of(cliente));

        HttpResponse<String> correcto = llamar("POST", "/api/v1/auth/login", null,
                "{\"email\":\"cliente@prueba.cl\",\"password\":\"clave123\"}");
        HttpResponse<String> incorrecto = llamar("POST", "/api/v1/auth/login", null,
                "{\"email\":\"cliente@prueba.cl\",\"password\":\"otra-clave\"}");

        assertEquals(200, correcto.statusCode());
        assertTrue(correcto.body().contains("\"token\""));
        assertEquals(401, incorrecto.statusCode());
    }

    @Test
    void unTokenVigenteSePuedeRenovarYSirve() throws Exception {
        Usuario admin = cuenta("ADMIN");
        when(usuarios.findByEmail("admin@prueba.cl")).thenReturn(Optional.of(admin));

        HttpResponse<String> respuesta =
                llamar("POST", "/api/v1/auth/renovar", jwt.generar(admin), null);

        assertEquals(200, respuesta.statusCode());
        String nuevo = respuesta.body().replaceAll(".*\"token\":\"([^\"]+)\".*", "$1");
        assertEquals("ADMIN", jwt.leer(nuevo).get("rol", String.class));
    }

    @Test
    void noSeRenuevaSinTokenNiConUnTokenAlterado() throws Exception {
        String valido = jwt.generar(cuenta("CLIENTE"));
        String alterado = valido.substring(0, valido.length() - 4) + "AAAA";

        assertEquals(401, llamar("POST", "/api/v1/auth/renovar", null, null).statusCode());
        assertEquals(401, llamar("POST", "/api/v1/auth/renovar", alterado, null).statusCode());
    }

    @Test
    void laRenovacionRespetaLaDuracionMaximaDeLaSesion() throws Exception {
        Usuario cliente = cuenta("CLIENTE");
        long haceSieteHorasYMedia = System.currentTimeMillis() - 27_000_000L;
        long haceNueveHoras = System.currentTimeMillis() - 32_400_000L;

        // A media hora del límite, el token ya no dura las 2 horas completas.
        String casiAlLimite = jwt.generar(cliente, haceSieteHorasYMedia);
        long vence = jwt.leer(casiAlLimite).getExpiration().getTime();
        assertTrue(vence <= haceSieteHorasYMedia + 28_800_000L);

        // Pasadas las 8 horas, el token nace vencido y no sirve para renovar.
        String fueraDePlazo = jwt.generar(cliente, haceNueveHoras);
        assertEquals(401, llamar("POST", "/api/v1/auth/renovar", fueraDePlazo, null).statusCode());
    }

    @Test
    void laDocumentacionOpenApiIncluyeLaRenovacion() throws Exception {
        HttpResponse<String> respuesta = llamar("GET", "/v3/api-docs", null, null);

        assertEquals(200, respuesta.statusCode());
        assertTrue(respuesta.body().contains("/api/v1/auth/renovar"));
    }
}
