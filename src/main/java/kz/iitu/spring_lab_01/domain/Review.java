package kz.iitu.spring_lab_01.domain;

import jakarta.persistence.*;

@Entity
@Table(name = "review")
public class Review {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "book_title", nullable = false, length = 150)
    private String bookTitle;

    @Column(nullable = false, length = 80)
    private String reader;

    @Column(nullable = false)
    private int rating;

    @Column(nullable = false, length = 500)
    private String comment;

    protected Review() {}

    public Review(String bookTitle, String reader, int rating, String comment) {
        this.bookTitle = bookTitle;
        this.reader = reader;
        this.rating = rating;
        this.comment = comment;
    }

    public Review(Long id, String bookTitle, String reader, int rating, String comment) {
        this.id = id;
        this.bookTitle = bookTitle;
        this.reader = reader;
        this.rating = rating;
        this.comment = comment;
    }

    public Long getId() { return id; }
    public String getBookTitle() { return bookTitle; }
    public String getReader() { return reader; }
    public int getRating() { return rating; }
    public String getComment() { return comment; }
}
