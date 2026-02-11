package s29154.task12.mvc.entities.genre.service;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import s29154.task12.mvc.entities.genre.Genre;
import s29154.task12.mvc.entities.genre.repository.GenreRepository;

import java.util.List;
import java.util.Optional;

@Service
public class GenreService {
    @Autowired
    private GenreRepository genreRepository;

    public List<Genre> findAll() {
        return (List<Genre>) genreRepository.findAll();
    }
    public Optional<Genre> findById(Long id) {
        return genreRepository.findById(id);
    }
    public boolean existsByName(String name){
        return genreRepository.existsByName(name);
    }

    public Optional<Genre> findByName(String name){
        return genreRepository.findByName(name);
    }
    @Transactional
    public void delete(Genre genre){
        genreRepository.delete(genre);
    }
    @Transactional
    public Genre save(Genre genre){
        return genreRepository.save(genre);
    }
}
