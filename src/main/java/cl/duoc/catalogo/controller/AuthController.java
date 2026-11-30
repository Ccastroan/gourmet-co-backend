package cl.duoc.catalogo.controller;

import cl.duoc.catalogo.service.AuthService;
import cl.duoc.catalogo.service.AuthService.AuthResponse;
import cl.duoc.catalogo.service.AuthService.LoginRequest;
import cl.duoc.catalogo.service.AuthService.RegistroRequest;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/auth")
@Tag(name = "Autenticación", description = "Registro e inicio de sesión con JWT")
public class AuthController {
    private final AuthService servicio;

    public AuthController(AuthService servicio) {
        this.servicio = servicio;
    }

    @Operation(summary = "Registrar un cliente")
    @ApiResponse(responseCode = "201", description = "Cuenta creada; devuelve el token")
    @ApiResponse(responseCode = "400", description = "Datos inválidos", content = @Content)
    @ApiResponse(responseCode = "409", description = "Correo ya registrado", content = @Content)
    @PostMapping("/registro")
    @ResponseStatus(HttpStatus.CREATED)
    public AuthResponse registro(@RequestBody RegistroRequest datos) {
        return servicio.registrar(datos);
    }

    @Operation(summary = "Iniciar sesión")
    @ApiResponse(responseCode = "200", description = "Devuelve el token JWT y el rol")
    @ApiResponse(responseCode = "401", description = "Credenciales incorrectas", content = @Content)
    @PostMapping("/login")
    public AuthResponse login(@RequestBody LoginRequest datos) {
        return servicio.iniciarSesion(datos);
    }

    @Operation(summary = "Renovar el token",
            description = "Con un token vigente entrega uno nuevo. La sesión dura como máximo 8 horas desde el login.")
    @ApiResponse(responseCode = "200", description = "Token nuevo")
    @ApiResponse(responseCode = "401", description = "Token ausente, no válido o vencido, o sesión en su máximo", content = @Content)
    @SecurityRequirement(name = "bearerAuth")
    @PostMapping("/renovar")
    public AuthResponse renovar(
            @Parameter(hidden = true) @RequestHeader(HttpHeaders.AUTHORIZATION) String cabecera) {
        // La seguridad ya exigió un token válido antes de llegar aquí.
        return servicio.renovar(cabecera.substring("Bearer ".length()));
    }
}