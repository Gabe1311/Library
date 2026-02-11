package s29154.task12.mvc.entities.user.repository;

import org.springframework.data.domain.Sort;
import org.springframework.data.repository.CrudRepository;
import s29154.task12.mvc.entities.user.UserRole;

import java.util.List;
import java.util.Optional;

public interface UserRoleRepository extends CrudRepository<UserRole, Long> {
    Optional<UserRole> findByName(String name);
    List<UserRole> findAll(Sort id);
}
