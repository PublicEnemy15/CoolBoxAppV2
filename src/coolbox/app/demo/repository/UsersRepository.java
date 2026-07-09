package coolbox.app.demo.repository;

import coolbox.app.demo.entities.UserEntity;
import java.util.Optional;

public interface UsersRepository {
    Optional<UserEntity> findByUsername(String username) throws Exception;
    Optional<UserEntity> findById(int id) throws Exception;
    void save(UserEntity user) throws Exception;
}
