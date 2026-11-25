package kz.iitu.spring_lab_01.web;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;

public record CreateReviewRequest(
        @NotBlank String bookTitle,
        @NotBlank String reader,
        @Min(1) @Max(5) int rating,
        String comment
) {}
