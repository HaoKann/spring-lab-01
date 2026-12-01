package kz.iitu.spring_lab_01.domain;

import jakarta.persistence.*;
import java.time.LocalDate;

@Entity
@Table(name = "loan")
public class Loan {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "book_title", nullable = false, length = 200)
    private String bookTitle;

    @Column(nullable = false, length = 100)
    private String borrower;

    @Column(name = "due_date", nullable = false)
    private LocalDate dueDate;

    private boolean returned = false;
    private boolean overdue = false;

    public Long getId() { return id; }
    public String getBookTitle() { return bookTitle; }
    public String getBorrower() { return borrower; }
    public LocalDate getDueDate() { return dueDate; }
    public boolean isReturned() { return returned; }
    public boolean isOverdue() { return overdue; }
}
