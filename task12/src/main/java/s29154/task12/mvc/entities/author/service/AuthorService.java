package s29154.task12.mvc.entities.author.service;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import s29154.task12.mvc.entities.author.Author;
import s29154.task12.mvc.entities.author.repository.AuthorRepository;

@Service
public class AuthorService {
@Autowired
private AuthorRepository authorRepository;


    @Transactional
    public Author save(Author author) {
        return authorRepository.save(author);
    }
    @Transactional
    public void delete(Author author) {
        authorRepository.delete(author);
    }

    public Author findByName(String name) {
        return authorRepository.findByName(name).get();
    }
    public boolean existsByName(String name) {
        return authorRepository.existsByName(name);
    }
}
