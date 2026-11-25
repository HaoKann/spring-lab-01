package kz.iitu.spring_lab_01.repository;

import kz.iitu.spring_lab_01.domain.Review;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;
import org.springframework.boot.test.autoconfigure.orm.jpa.TestEntityManager;

import static org.assertj.core.api.Assertions.assertThat;

@DataJpaTest
class ReviewRepositoryTest {

    @Autowired ReviewRepository repository;
    @Autowired TestEntityManager em;

    @Test
    void findsReviewsForBookSortedByRatingDescending() {
        em.persist(new Review("Dune", "Alice", 3, "Okay"));
        em.persist(new Review("Dune", "Bob", 5, "Best"));
        em.persist(new Review("Dune", "Charlie", 4, "Good"));
        em.flush();
        em.clear();

        var found = repository.findByBookTitleAndRatingGreaterThanEqualOrderByRatingDesc("Dune", 3);

        assertThat(found)
                .extracting(Review::getRating)
                .containsExactly(5, 4, 3);
    }

    @Test
    void excludesOtherBooksAndRatingsBelowThreshold() {
        em.persist(new Review("Dune", "Alice", 5, "Great"));
        em.persist(new Review("Dune", "Bob", 2, "Weak"));
        em.persist(new Review("Foundation", "Charlie", 5, "Other book"));
        em.flush();
        em.clear();

        var found = repository.findByBookTitleAndRatingGreaterThanEqualOrderByRatingDesc("Dune", 4);

        assertThat(found)
                .extracting(Review::getReader)
                .containsExactly("Alice");
    }
}
