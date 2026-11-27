package cl.duoc.catalogo.controller;

import cl.duoc.catalogo.model.Pedido;
import cl.duoc.catalogo.service.PedidosService;
import cl.duoc.catalogo.service.PedidosService.PedidoRequest;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/pedidos")
@Tag(name = "Pedidos", description = "Órdenes de compra")
@SecurityRequirement(name = "bearerAuth")
public class PedidosController {
    private final PedidosService servicio;

    public PedidosController(PedidosService servicio) {
        this.servicio = servicio;
    }

    @Operation(summary = "Crear un pedido (CLIENTE o ADMIN)")
    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public Pedido crear(@RequestBody PedidoRequest datos, Authentication usuario) {
        // El correo sale del token, no de la petición.
        return servicio.crear(usuario.getName(), datos);
    }

    @Operation(summary = "Listar órdenes (ADMIN o VENDEDOR)")
    @GetMapping
    public List<Pedido> listar() {
        return servicio.listar();
    }

    @Operation(summary = "Ver el detalle de una orden (ADMIN o VENDEDOR)")
    @GetMapping("/{id}")
    public Pedido detalle(@PathVariable("id") String id) {
        return servicio.detalle(id);
    }
}