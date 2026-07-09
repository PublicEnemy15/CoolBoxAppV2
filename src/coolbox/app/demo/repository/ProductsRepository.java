package coolbox.app.demo.repository;

import coolbox.app.demo.entities.ProductEntity;
import java.util.List;
import java.util.Optional;

public interface ProductsRepository {
    
    List<ProductEntity> getProductsPaginated(int limit, Integer lastId) throws Exception;

    List<ProductEntity> getActiveProducts() throws Exception;

    Optional<ProductEntity> findById(int id) throws Exception;

    void save(ProductEntity product) throws Exception;

    void update(ProductEntity product) throws Exception;

    void delete(int id) throws Exception;
}
