package cl.duoc.catalogo.repository;

import cl.duoc.catalogo.model.Producto;
import org.bson.types.ObjectId;
import org.springframework.data.mongodb.repository.MongoRepository;

public interface RepositorioProductos extends MongoRepository<Producto, ObjectId> {
}