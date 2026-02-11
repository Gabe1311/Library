package s29154.task12.mvc.entities.author.repository;

import org.springframework.data.repository.CrudRepository;
import s29154.task12.mvc.entities.author.Author;

import java.util.Optional;

public interface AuthorRepository extends CrudRepository<Author, Long> {
    Optional<Author> findByName(String name);
    boolean existsByName(String name);
}
