package kz.iitu.spring_lab_01.service;

import kz.iitu.spring_lab_01.domain.Review;
import kz.iitu.spring_lab_01.repository.ReviewRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.NullAndEmptySource;
import org.junit.jupiter.params.provider.ValueSource;

import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.BDDMockito.given;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;

@ExtendWith(MockitoExtension.class)
class ReviewServiceTest {

    @Mock ReviewRepository repository;
    @InjectMocks ReviewService service;

    @Test
    void returnsExistingReviewById() {
        var review = new Review(1L, "Dune", "Damir", 5, "Masterpiece");
        given(repository.findById(1L)).willReturn(Optional.of(review));

        Review found = service.byId(1L);

        assertThat(found.getBookTitle()).isEqualTo("Dune");
        assertThat(found.getRating()).isEqualTo(5);
    }

    @Test
    void throwsNotFoundExceptionWhenReviewIsMissing() {
        given(repository.findById(99L)).willReturn(Optional.empty());

        assertThatThrownBy(() -> service.byId(99L))
                .isInstanceOf(ReviewNotFoundException.class)
                .hasMessageContaining("99");
    }

    @Test
    void creatingReviewPersistsTrimmedCommentToRepository() {
        given(repository.existsByBookTitleAndReader("Dune", "Damir")).willReturn(false);
        given(repository.save(any(Review.class))).willAnswer(inv -> inv.getArgument(0));

        service.create("Dune", "Damir", 5, "  Great sci-fi  ");

        var saved = ArgumentCaptor.forClass(Review.class);
        verify(repository).save(saved.capture());
        assertThat(saved.getValue().getBookTitle()).isEqualTo("Dune");
        assertThat(saved.getValue().getReader()).isEqualTo("Damir");
        assertThat(saved.getValue().getComment()).isEqualTo("Great sci-fi");
    }

    @Test
    void rejectsSecondReviewBySameReaderForSameBook() {
        given(repository.existsByBookTitleAndReader("Dune", "Damir")).willReturn(true);

        assertThatThrownBy(() -> service.create("Dune", "Damir", 4, "Second try"))
                .isInstanceOf(DuplicateReviewException.class)
                .hasMessageContaining("Damir");

        verify(repository, never()).save(any());
    }

    @ParameterizedTest
    @NullAndEmptySource
    @ValueSource(strings = "   ")
    void blankOrNullCommentDefaultsToNoComment(String rawComment) {
        given(repository.existsByBookTitleAndReader("Dune", "Damir")).willReturn(false);
        given(repository.save(any(Review.class))).willAnswer(inv -> inv.getArgument(0));

        Review created = service.create("Dune", "Damir", 5, rawComment);

        assertThat(created.getComment()).isEqualTo("No comment");
    }

}
