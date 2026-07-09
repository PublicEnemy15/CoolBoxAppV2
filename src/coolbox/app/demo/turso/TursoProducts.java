package coolbox.app.demo.turso;

import coolbox.app.demo.entities.ProductEntity;
import coolbox.app.demo.repository.ProductsRepository;
import java.util.Collections;
import java.util.List;
import java.util.Optional;

public class TursoProducts implements ProductsRepository {

    @Override
    public List<ProductEntity> getProductsPaginated(int limit, Integer lastId) throws Exception {
        // TODO: Implementar consulta SQL con LibSQL para paginación keyset
        return Collections.emptyList();
    }

    @Override
    public List<ProductEntity> getActiveProducts() throws Exception {
        // TODO: Implementar consulta SQL para obtener productos activos
        return Collections.emptyList();
    }

    @Override
    public Optional<ProductEntity> findById(int id) throws Exception {
        // TODO: Implementar búsqueda por ID
        return Optional.empty();
    }

    @Override
    public void save(ProductEntity product) throws Exception {
        // TODO: Implementar insert en base de datos
    }

    @Override
    public void update(ProductEntity product) throws Exception {
        // TODO: Implementar update en base de datos
    }

    @Override
    public void delete(int id) throws Exception {
        // TODO: Implementar delete lógico en base de datos
    }
}
