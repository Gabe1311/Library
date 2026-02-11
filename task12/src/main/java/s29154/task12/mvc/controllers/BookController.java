package s29154.task12.mvc.controllers;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import s29154.task12.mvc.entities.author.Author;
import s29154.task12.mvc.entities.author.service.AuthorService;
import s29154.task12.mvc.entities.book.Book;
import s29154.task12.mvc.entities.book.dto.BookDTO;
import s29154.task12.mvc.entities.book.service.BookService;
import s29154.task12.mvc.entities.genre.Genre;
import s29154.task12.mvc.entities.genre.service.GenreService;
import s29154.task12.mvc.entities.user.User;
import s29154.task12.mvc.entities.user.service.UserService;

import java.util.*;
import java.util.stream.Collectors;

@Controller
@RequestMapping("/books")
public class BookController {

    @Autowired
    private BookService bookService;
    @Autowired
    private UserService userService;
    @Autowired
    private GenreService genreService;
    @Autowired
    private AuthorService authorService;

    @GetMapping("/list")
    public String listBooks(@RequestParam(required = false) String genre,
                            @RequestParam(required = false) String keyword,
                            Model model) {

        List<Book> books;
        if (genre != null && !genre.isEmpty()) {
            books = bookService.searchByGenre(genre);
        } else if (keyword != null && !keyword.isEmpty()) {
            books = bookService.searchByTitle(keyword);
        } else {
            books = bookService.getAllBooks();
        }

        model.addAttribute("books", books);
        return "books-list";
    }

    @GetMapping("/add")
    @PreAuthorize("hasRole('LIBRARIAN')")
    public String showAddForm(Model model) {
        model.addAttribute("book", new BookDTO());
        model.addAttribute("genre", genreService.findAll());
        return "book-add-form";
    }

    @PostMapping("/add")
    @PreAuthorize("hasRole('LIBRARIAN')")
    public String addBook(@ModelAttribute BookDTO dto,
                          @AuthenticationPrincipal UserDetails userDetails) {

        User user = userService.findByEmail(userDetails.getUsername());

        Book book = new Book();
        book.setTitle(dto.getTitle());
        book.setDescription(dto.getDescription());
        System.out.println(user.getPublisher().getName());
        book.setPublisher(user.getPublisher());

        if (dto.getGenre() != null && !dto.getGenre().trim().isEmpty()) {
            Genre genre = genreService.findByName(dto.getGenre().trim())
                    .orElseGet(() -> genreService.save(new Genre(dto.getGenre().trim())));
            book.setGenre(genre);
        }

        Set<Author> authors = new HashSet<>();
        for (String authorName : dto.getAuthors()) {
            Author author;
            if (authorService.existsByName(authorName)) {
                author = authorService.findByName(authorName);
            } else {
                author = new Author();
                author.setName(authorName);
                authorService.save(author);
            }
            authors.add(author);
        }

        book.setAuthors(authors);
        bookService.save(book);

        return "redirect:/books/list";
    }

    @GetMapping("/edit/{id}")
    @PreAuthorize("hasRole('LIBRARIAN')")
    public String showEditForm(@PathVariable Long id, Model model) {

        Book book = bookService.findById(id)
                .orElseThrow(() -> new RuntimeException("Book not found"));

        BookDTO dto = new BookDTO(
                book.getTitle(),
                book.getAuthors().stream()
                        .map(Author::getName)
                        .toList(),
                book.getPublisher() != null ? book.getPublisher().getName() : "",
                book.getDescription(),
                book.getGenre() != null ? book.getGenre().getName() : ""
        );

        model.addAttribute("book", dto);
        model.addAttribute("bookId", id);
        model.addAttribute("genres", genreService.findAll());

        return "book-edit-form";
    }



    @PostMapping("/edit/{id}")
    @PreAuthorize("hasRole('LIBRARIAN')")
    public String editBook(@PathVariable Long id,
                           @ModelAttribute BookDTO dto,
                           @AuthenticationPrincipal UserDetails userDetails) {

        Book book = bookService.findById(id)
                .orElseThrow(() -> new RuntimeException("Book not found"));

        book.setTitle(dto.getTitle());
        book.setDescription(dto.getDescription());


        if (dto.getGenre() != null) {
            Genre genre = genreService.findByName(dto.getGenre().trim())
                    .orElseGet(() -> genreService.save(new Genre(dto.getGenre().trim())));
            book.setGenre(genre);
        }

        book.getAuthors().clear();

        Set<Author> authors = dto.getAuthors().stream()
                .map(String::trim)
                .filter(name -> !name.isEmpty())
                .map(name -> {
                    Author author = authorService.findByName(name);

                    author.addBook(book);
                    return author;
                })
                .collect(Collectors.toSet());

        book.getAuthors().addAll(authors);

        bookService.save(book);

        return "redirect:/books/list";
    }




    @PostMapping("/delete/{id}")
    @PreAuthorize("hasRole('LIBRARIAN')")
    public String deleteBook(@PathVariable Long id) {
        Book book = bookService.findById(id)
                .orElseThrow(() -> new RuntimeException("Book not found"));


        for (Author author : book.getAuthors()) {
            author.getBook().remove(book);
        }
        book.getAuthors().clear();

        bookService.save(book);

        bookService.deleteById(id);

        return "redirect:/books/list";
    }

}

