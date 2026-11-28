package cl.duoc.catalogo.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import cl.duoc.catalogo.model.Pedido;
import cl.duoc.catalogo.model.Producto;
import cl.duoc.catalogo.repository.RepositorioPedidos;
import cl.duoc.catalogo.service.PedidosService.LineaRequest;
import cl.duoc.catalogo.service.PedidosService.PedidoRequest;
import java.math.BigDecimal;
import java.util.List;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.data.mongodb.core.MongoOperations;
import org.springframework.data.mongodb.core.query.Query;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;

// Prueba las reglas de los pedidos sin conectarse a MongoDB: la base se simula con Mockito.
class PedidosServiceTest {
    private RepositorioPedidos pedidos;
    private MongoOperations mongo;
    private PedidosService servicio;

    @BeforeEach
    void preparar() {
        pedidos = mock(RepositorioPedidos.class);
        mongo = mock(MongoOperations.class);
        servicio = new PedidosService(pedidos, mongo);
    }

    private Producto producto(int id, String nombre, String precio, boolean disponible) {
        Producto p = new Producto(id, nombre, "/img/prueba.jpg", new BigDecimal(precio));
        p.setDisponible(disponible);
        return p;
    }

    private PedidoRequest pedidoCon(LineaRequest... lineas) {
        return new PedidoRequest(List.of(lineas));
    }

    @Test
    void calculaElTotalConLosPreciosDeLaBase() {
        when(mongo.findOne(any(Query.class), eq(Producto.class))).thenReturn(
                producto(1, "Café", "9990", true),
                producto(2, "Chocolate", "3790.50", true));
        when(pedidos.insert(any(Pedido.class))).thenAnswer(llamada -> llamada.getArgument(0));

        Pedido guardado = servicio.crear("cliente@gourmet.cl",
                pedidoCon(new LineaRequest(1, 2), new LineaRequest(2, 1)));

        // 9990 x 2 + 3790.50 x 1
        assertEquals(0, new BigDecimal("23770.50").compareTo(guardado.getTotal()));
        assertEquals(2, guardado.getLineas().size());
        assertEquals("cliente@gourmet.cl", guardado.getClienteEmail());
    }

    @Test
    void rechazaUnProductoQueNoExiste() {
        when(mongo.findOne(any(Query.class), eq(Producto.class))).thenReturn(null);

        ResponseStatusException error = assertThrows(ResponseStatusException.class,
                () -> servicio.crear("cliente@gourmet.cl", pedidoCon(new LineaRequest(99, 1))));

        assertEquals(HttpStatus.BAD_REQUEST, error.getStatusCode());
        verify(pedidos, never()).insert(any(Pedido.class));
    }

    @Test
    void rechazaUnProductoSinStock() {
        when(mongo.findOne(any(Query.class), eq(Producto.class)))
                .thenReturn(producto(7, "Jamón", "12300", false));

        ResponseStatusException error = assertThrows(ResponseStatusException.class,
                () -> servicio.crear("cliente@gourmet.cl", pedidoCon(new LineaRequest(7, 1))));

        assertEquals(HttpStatus.CONFLICT, error.getStatusCode());
        verify(pedidos, never()).insert(any(Pedido.class));
    }

    @Test
    void rechazaUnaCantidadInvalida() {
        ResponseStatusException error = assertThrows(ResponseStatusException.class,
                () -> servicio.crear("cliente@gourmet.cl", pedidoCon(new LineaRequest(1, 0))));

        assertEquals(HttpStatus.BAD_REQUEST, error.getStatusCode());
        verify(pedidos, never()).insert(any(Pedido.class));
    }
}