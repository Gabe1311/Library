package s29154.task12.mvc.entities.book.dto;

import java.util.ArrayList;
import java.util.List;

public class BookDTO {
    private String title;
    private List<String> authors = new ArrayList<>();
    private String publisher;
    private String description;
    private String genre;


    public BookDTO() {
    }

    public BookDTO(String title, List<String> authors, String publisher, String description, String genre) {
        this.title = title;
        this.authors = authors;
        this.publisher = publisher;
        this.description = description;
        this.genre = genre;
    }

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public List<String> getAuthors() {
        return authors;
    }

    public void setAuthors(List<String> authors) {
        this.authors = authors;
    }

    public String getPublisher() {
        return publisher;
    }

    public void setPublisher(String publisher) {
        this.publisher = publisher;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public String getGenre() {
        return genre;
    }

    public void setGenre(String genre) {
        this.genre = genre;
    }
}
