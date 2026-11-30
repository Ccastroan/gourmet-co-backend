package cl.duoc.catalogo.model;

import org.bson.types.ObjectId;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;
import org.springframework.data.mongodb.core.mapping.Field;

import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonProperty;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Getter;
import lombok.Setter;
import java.math.BigDecimal;
import org.springframework.data.mongodb.core.mapping.FieldType;

// Lombok genera los métodos de acceso durante la compilación.
@Getter
@Setter
@Document(collection = "productos")
public class Producto {
    @Id
    @com.fasterxml.jackson.annotation.JsonIgnore
    private ObjectId _id;

    @Schema(description = "Identificador del producto", example = "1")
    @Field("id")
    private int id;

    @Schema(description = "Nombre que se muestra en el catálogo", example = "Café Huila en grano")
    private String nombre;

    @Schema(description = "URL de la imagen del producto", example = "/img/prod-cafe.jpg")
    private String imagen;

    @Schema(description = "Precio en pesos chilenos (CLP)", example = "9990")
    @Field(targetType = FieldType.DECIMAL128)
    private BigDecimal precio;


    private String categoria;
    private String descripcion;
    private boolean disponible;
    private boolean oferta;

    public Producto() {
    }

    // Jackson usa este constructor para crear un producto a partir del JSON local.
    @JsonCreator
    public Producto(
            @JsonProperty("id") int id,
            @JsonProperty("nombre") String nombre,
            @JsonProperty("imagen") String imagen,
            @JsonProperty("precio") BigDecimal precio) {
        this.id = id;
        this.nombre = nombre;
        this.imagen = imagen;
        this.precio = precio;
    }
}
