package s29154.task12.mvc.entities.user.repository;

import org.springframework.data.repository.CrudRepository;
import s29154.task12.mvc.entities.user.User;

import java.util.Optional;

public interface UserRepository extends CrudRepository<User, Long> {
    Optional<User> findByEmail(String email);

    boolean existsByEmail(String email);
}
