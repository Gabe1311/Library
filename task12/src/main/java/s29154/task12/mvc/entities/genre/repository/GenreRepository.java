package s29154.task12.mvc.entities.genre.repository;

import org.springframework.data.repository.CrudRepository;
import s29154.task12.mvc.entities.genre.Genre;

import java.util.Optional;

public interface GenreRepository extends CrudRepository<Genre, Long> {
    boolean existsByName(String name);
    Optional<Genre> findByName(String name);
}
