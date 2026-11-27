package cl.duoc.catalogo.service;

import cl.duoc.catalogo.model.Pedido;
import cl.duoc.catalogo.model.Producto;
import cl.duoc.catalogo.repository.RepositorioPedidos;
import java.math.BigDecimal;
import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import org.springframework.data.domain.Sort;
import org.springframework.data.mongodb.core.MongoOperations;
import org.springframework.data.mongodb.core.query.Criteria;
import org.springframework.data.mongodb.core.query.Query;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

@Service
public class PedidosService {
    public record LineaRequest(int productoId, int cantidad) {}
    public record PedidoRequest(List<LineaRequest> lineas) {}

    private final RepositorioPedidos pedidos;
    private final MongoOperations mongo;

    public PedidosService(RepositorioPedidos pedidos, MongoOperations mongo) {
        this.pedidos = pedidos;
        this.mongo = mongo;
    }

    public Pedido crear(String email, PedidoRequest datos) {
        if (datos.lineas() == null || datos.lineas().isEmpty()) {
            throw error(HttpStatus.BAD_REQUEST, "El pedido está vacío.");
        }

        List<Pedido.Linea> lineas = new ArrayList<>();
        BigDecimal total = BigDecimal.ZERO;

        for (LineaRequest pedida : datos.lineas()) {
            if (pedida == null || pedida.cantidad() < 1 || pedida.cantidad() > 99) {
                throw error(HttpStatus.BAD_REQUEST, "La cantidad debe estar entre 1 y 99.");
            }
            Query filtro = Query.query(Criteria.where("id").is(pedida.productoId()));
            Producto producto = mongo.findOne(filtro, Producto.class);
            if (producto == null) {
                throw error(HttpStatus.BAD_REQUEST, "Un producto del pedido no existe.");
            }
            if (!producto.isDisponible()) {
                throw error(HttpStatus.CONFLICT, "Un producto no está disponible.");
            }
            // El precio sale de la base de datos, nunca del navegador.
            lineas.add(new Pedido.Linea(producto.getId(), producto.getNombre(),
                    pedida.cantidad(), producto.getPrecio()));
            total = total.add(producto.getPrecio()
                    .multiply(BigDecimal.valueOf(pedida.cantidad())));
        }

        Pedido pedido = new Pedido();
        pedido.setClienteEmail(email);
        pedido.setFecha(Instant.now());
        pedido.setLineas(lineas);
        pedido.setTotal(total);
        return pedidos.insert(pedido);
    }

    public List<Pedido> listar() {
        return pedidos.findAll(Sort.by(Sort.Direction.DESC, "fecha"));
    }

    public Pedido detalle(String id) {
        return pedidos.findById(id)
                .orElseThrow(() -> error(HttpStatus.NOT_FOUND, "Esa orden no existe."));
    }

    private ResponseStatusException error(HttpStatus estado, String mensaje) {
        return new ResponseStatusException(estado, mensaje);
    }
}