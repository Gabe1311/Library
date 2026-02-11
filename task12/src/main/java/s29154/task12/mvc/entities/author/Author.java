package s29154.task12.mvc.entities.author;

import jakarta.persistence.*;
import s29154.task12.mvc.entities.book.Book;

import java.util.HashSet;
import java.util.Set;

@Entity
public class Author {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    private String name;

    @ManyToMany(mappedBy = "authors", cascade = CascadeType.PERSIST, fetch = FetchType.EAGER)
    private Set<Book> books = new HashSet<>();

    public Author() {}
    public Author(String name) { this.name = name; }

    // getters & setters

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public Set<Book> getBook() { return books; }
    public void setBook(Set<Book> book) { this.books = book; }
    public void addBook(Book book) { this.books.add(book); }
    public void removeBook(Book book) { this.books.remove(book); }

}
