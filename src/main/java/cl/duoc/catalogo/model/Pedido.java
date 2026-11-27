package cl.duoc.catalogo.model;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;
import org.springframework.data.mongodb.core.mapping.Field;
import org.springframework.data.mongodb.core.mapping.FieldType;

@Getter
@Setter
@Document(collection = "pedidos")
public class Pedido {
    @Id
    private String id;
    private String clienteEmail;
    private Instant fecha;
    private List<Linea> lineas;

    @Field(targetType = FieldType.DECIMAL128)
    private BigDecimal total;

    // Guarda nombre y precio del momento de la compra.
    @Getter
    @Setter
    @NoArgsConstructor
    @AllArgsConstructor
    public static class Linea {
        private int productoId;
        private String nombre;
        private int cantidad;

        @Field(targetType = FieldType.DECIMAL128)
        private BigDecimal precioUnitario;
    }
}