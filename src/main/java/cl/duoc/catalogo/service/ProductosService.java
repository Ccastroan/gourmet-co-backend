package cl.duoc.catalogo.service;

import cl.duoc.catalogo.model.Producto;
import cl.duoc.catalogo.repository.RepositorioProductos;
import java.util.List;

import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;

import org.springframework.data.mongodb.core.FindAndReplaceOptions;
import org.springframework.data.mongodb.core.MongoOperations;
import org.springframework.data.mongodb.core.query.Criteria;
import org.springframework.data.mongodb.core.query.Query;

@Service
public class ProductosService {
    private final RepositorioProductos repositorio;
    private final MongoOperations mongo;

    public ProductosService(RepositorioProductos repositorio, MongoOperations mongo) {
        this.repositorio = repositorio;
        this.mongo = mongo;
    }

    public List<Producto> listar() {
        return repositorio.findAll(Sort.by(Sort.Direction.ASC, "id"));
    }

    public Producto crear(Producto nuevo) {
        // MongoDB genera el _id de la ficha nueva.
        nuevo.set_id(null);
        return repositorio.insert(nuevo);
    }

    public Producto actualizar(Producto cambios) {
        // Busca por el número que usa Gourmet & Co.
        Query filtro = Query.query(Criteria.where("id").is(cambios.getId()));

        // MongoDB usa el _id de la ficha encontrada.
        cambios.set_id(null);
        return mongo.findAndReplace(filtro, cambios, FindAndReplaceOptions.options().returnNew());
    }
    public boolean eliminar(int id){
        //Borrar por el numero que ocupa Gourmet & co. y avisa si hay una ficha
        Query filtro = Query.query(Criteria.where("id").is(id));
        return mongo.remove(filtro, Producto.class).getDeletedCount()> 0;

    }
}