package cl.duoc.catalogo.controller;

import cl.duoc.catalogo.model.Producto;
import cl.duoc.catalogo.service.ProductosService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.ArraySchema;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import java.util.List;
import org.springframework.dao.DuplicateKeyException;
import org.springframework.http.HttpStatus;
import org.springframework.util.StringUtils;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;

@RestController
@RequestMapping("/api/v1/productos")
@Tag(name = "Productos", description = "Catálogo de productos")
public class ProductosController {
    private final ProductosService servicio;

    public ProductosController(ProductosService servicio) {
        this.servicio = servicio;
    }

    @Operation(summary = "Listar los productos",
            description = "Devuelve el catálogo completo. Es público.")
    @ApiResponse(responseCode = "200", description = "Lista de productos. Si está vacío, devuelve [].",
            content = @Content(mediaType = "application/json",
                    array = @ArraySchema(schema = @Schema(implementation = Producto.class))))
    @GetMapping
    public List<Producto> listar() {
        return servicio.listar();
    }

    @Operation(summary = "Crear un producto (ADMIN)")
    @ApiResponse(responseCode = "201", description = "Producto creado")
    @ApiResponse(responseCode = "400", description = "Datos inválidos", content = @Content)
    @ApiResponse(responseCode = "401", description = "Sin token", content = @Content)
    @ApiResponse(responseCode = "403", description = "Rol sin permiso", content = @Content)
    @ApiResponse(responseCode = "409", description = "El ID ya existe", content = @Content)
    @SecurityRequirement(name = "bearerAuth")
    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public Producto crear(@RequestBody Producto producto) {
        validarProducto(producto);
        try {
            return servicio.crear(producto);
        } catch (DuplicateKeyException error) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT, "Ese ID de producto ya existe.", error);
        }
    }

    @Operation(summary = "Actualizar un producto (ADMIN)")
    @ApiResponse(responseCode = "200", description = "Producto actualizado")
    @ApiResponse(responseCode = "400", description = "Datos inválidos", content = @Content)
    @ApiResponse(responseCode = "401", description = "Sin token", content = @Content)
    @ApiResponse(responseCode = "403", description = "Rol sin permiso", content = @Content)
    @ApiResponse(responseCode = "404", description = "Producto no encontrado", content = @Content)
    @SecurityRequirement(name = "bearerAuth")
    @PutMapping("/{id}")
    public Producto actualizar(@PathVariable("id") int id, @RequestBody Producto cambios) {
        cambios.setId(id);
        validarProducto(cambios);

        Producto actualizado = servicio.actualizar(cambios);
        if (actualizado == null) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Ese producto no existe.");
        }
        return actualizado;
    }

    @Operation(summary = "Eliminar un producto (ADMIN)")
    @ApiResponse(responseCode = "204", description = "Producto eliminado")
    @ApiResponse(responseCode = "401", description = "Sin token", content = @Content)
    @ApiResponse(responseCode = "403", description = "Rol sin permiso", content = @Content)
    @ApiResponse(responseCode = "404", description = "Producto no encontrado", content = @Content)
    @SecurityRequirement(name = "bearerAuth")
    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void eliminar(@PathVariable("id") int id) {
        if (!servicio.eliminar(id)) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Ese producto no existe.");
        }
    }

    private void validarProducto(Producto producto) {
        if (producto.getId() <= 0
                || !StringUtils.hasText(producto.getNombre())
                || !StringUtils.hasText(producto.getCategoria())
                || !StringUtils.hasText(producto.getImagen())
                || producto.getPrecio() == null
                || producto.getPrecio().signum() < 0) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST,
                    "Indica un ID positivo, nombre, categoría, imagen y precio mayor o igual a cero.");
        }
    }
}