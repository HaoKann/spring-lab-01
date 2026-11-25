package kz.iitu.spring_lab_01.service;

public class ReviewNotFoundException extends RuntimeException {
    public ReviewNotFoundException(Long id) {
        super("Review " + id + " not found");
    }
}
