package s29154.task12.mvc.entities.book.repository;

import org.springframework.data.repository.CrudRepository;
import s29154.task12.mvc.entities.book.Book;
import s29154.task12.mvc.entities.publisher.Publisher;

import java.util.List;


public interface BookRepository extends CrudRepository<Book, Long> {
    List<Book> findByGenreNameContainingIgnoreCase(String name);
    List<Book> findByTitleContainingIgnoreCase(String title);
    List<Book> findByPublisher(Publisher publisher);
}
