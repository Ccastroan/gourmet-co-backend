package cl.duoc.catalogo.repository;

import cl.duoc.catalogo.model.Pedido;
import org.springframework.data.mongodb.repository.MongoRepository;

public interface RepositorioPedidos extends MongoRepository<Pedido, String> {
}