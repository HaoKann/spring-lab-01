package kz.iitu.spring_lab_01.service;

public class DuplicateReviewException extends RuntimeException {
    public DuplicateReviewException(String bookTitle, String reader) {
        super("Reader " + reader + " has already reviewed " + bookTitle);
    }
}
