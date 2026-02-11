package s29154.task12.mvc.entities.publisher.repository;

import org.springframework.data.repository.CrudRepository;
import s29154.task12.mvc.entities.publisher.Publisher;

import java.util.Optional;

public interface PublisherRepository extends CrudRepository<Publisher, Long> {

    Optional<Publisher> findByName(String name);
    boolean existsByName(String name);
}
