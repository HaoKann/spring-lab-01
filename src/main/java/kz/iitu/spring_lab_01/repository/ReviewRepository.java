package kz.iitu.spring_lab_01.repository;

import kz.iitu.spring_lab_01.domain.Review;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface ReviewRepository extends JpaRepository<Review, Long> {

    boolean existsByBookTitleAndReader(String bookTitle, String reader);

    List<Review> findByBookTitleAndRatingGreaterThanEqualOrderByRatingDesc(String bookTitle, int minRating);
}
