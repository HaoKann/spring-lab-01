package kz.iitu.spring_lab_01.service;

import kz.iitu.spring_lab_01.domain.Review;
import kz.iitu.spring_lab_01.repository.ReviewRepository;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class ReviewService {

    private final ReviewRepository repository;

    public ReviewService(ReviewRepository repository) {
        this.repository = repository;
    }

    public Review byId(Long id) {
        return repository.findById(id)
                .orElseThrow(() -> new ReviewNotFoundException(id));
    }

    public List<Review> findAll() {
        return repository.findAll();
    }

    public Review create(String bookTitle, String reader, int rating, String comment) {
        if (repository.existsByBookTitleAndReader(bookTitle, reader)) {
            throw new DuplicateReviewException(bookTitle, reader);
        }
        if (rating < 1 || rating > 5) {
            throw new IllegalArgumentException("Rating must be between 1 and 5");
        }
        String normalizedComment = (comment == null || comment.isBlank())
                ? "No comment"
                : comment.trim();

        return repository.save(new Review(bookTitle, reader, rating, normalizedComment));
    }
}
