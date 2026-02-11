package s29154.task12.mvc.entities.book.service;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import s29154.task12.mvc.entities.book.Book;
import s29154.task12.mvc.entities.book.repository.BookRepository;
import s29154.task12.mvc.entities.publisher.Publisher;

import java.util.List;
import java.util.Optional;

@Service
public class BookService {

    @Autowired
    private BookRepository bookRepository;

    public List<Book> getAllBooks() {
        return (List<Book>) bookRepository.findAll();
    }

    public List<Book> searchByGenre(String genre) {
        return bookRepository.findByGenreNameContainingIgnoreCase(genre);
    }

    public List<Book> searchByTitle(String keyword) {
        return bookRepository.findByTitleContainingIgnoreCase(keyword);
    }

    @Transactional
    public void save(Book book) {
        bookRepository.save(book);
    }

    public Optional<Book> findById(Long id) {
        return bookRepository.findById(id);
    }
    @Transactional
    public void deleteById(Long id) {
        bookRepository.deleteById(id);
    }

    public List<Book> findByPublisher(Publisher publisher) {
        return bookRepository.findByPublisher(publisher);
    }
}
