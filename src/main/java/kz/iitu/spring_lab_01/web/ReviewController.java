package kz.iitu.spring_lab_01.web;

import jakarta.validation.Valid;
import kz.iitu.spring_lab_01.domain.Review;
import kz.iitu.spring_lab_01.service.ReviewService;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/reviews")
public class ReviewController {

    private final ReviewService service;

    public ReviewController(ReviewService service) {
        this.service = service;
    }

    @GetMapping("/{id}")
    public Review byId(@PathVariable Long id) {
        return service.byId(id);
    }

    @GetMapping
    public List<Review> all() {
        return service.findAll();
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public Review create(@Valid @RequestBody CreateReviewRequest request) {
        return service.create(request.bookTitle(), request.reader(), request.rating(), request.comment());
    }
}
