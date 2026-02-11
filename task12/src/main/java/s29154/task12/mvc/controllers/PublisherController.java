package s29154.task12.mvc.controllers;


import org.springframework.security.access.AccessDeniedException;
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
import s29154.task12.mvc.entities.publisher.Publisher;
import s29154.task12.mvc.entities.user.User;
import s29154.task12.mvc.entities.user.service.UserService;

import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

@Controller
@RequestMapping("/publisher")
@PreAuthorize("hasRole('PUBLISHER')")
public class PublisherController {
    private final UserService userService;
    private final BookService bookService;
    private final GenreService genreService;
    private final AuthorService authorService;

    public PublisherController(UserService userService, BookService bookService, GenreService genreService, AuthorService authorService) {
        this.userService = userService;
        this.bookService = bookService;
        this.genreService = genreService;
        this.authorService = authorService;
    }


    @GetMapping("/books")
    public String myBooks(@AuthenticationPrincipal UserDetails userDetails, Model model) {
        User user = userService.findByEmail(userDetails.getUsername());
        List<Book> books = bookService.findByPublisher(user.getPublisher());

        model.addAttribute("books", books);
        return "publisher-books";
    }


    @PostMapping("/books/delete/{bookId}")
    public String deleteBook(@PathVariable Long bookId,
                             @AuthenticationPrincipal UserDetails userDetails) {
        User user = userService.findByEmail(userDetails.getUsername());
        Book book = bookService.findById(bookId)
                .orElseThrow(() -> new RuntimeException("Book not found"));


        if (!book.getPublisher().equals(user.getPublisher())) {
            throw new RuntimeException("Cannot delete a book you don't own");
        }

        bookService.deleteById(bookId);
        return "redirect:/publisher/books";
    }

    @GetMapping("/books/edit/{id}")
    @PreAuthorize("hasRole('PUBLISHER')")
    public String showEditForm(@PathVariable Long id, Model model,
                               @AuthenticationPrincipal UserDetails userDetails) {
        User user = userService.findByEmail(userDetails.getUsername());
        Publisher publisher = user.getPublisher();

        Book book = bookService.findById(id)
                .orElseThrow(() -> new RuntimeException("Book not found"));

        if (!book.getPublisher().getId().equals(publisher.getId())) {
            throw new AccessDeniedException("You cannot edit this book");
        }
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

        return "publisher-book-edit";
    }



    @PostMapping("/books/edit/{id}")
    @PreAuthorize("hasRole('PUBLISHER')")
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

        return "redirect:/publisher/books";
    }


    @GetMapping("/books/add")
    @PreAuthorize("hasRole('PUBLISHER')")
    public String showAddForm(Model model) {
        model.addAttribute("book", new BookDTO());
        model.addAttribute("genre", genreService.findAll());
        return "publisher-book-add";
    }


    @PostMapping("/books/add")
    @PreAuthorize("hasRole('PUBLISHER')")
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

        return "redirect:/publisher/books";
    }

}
