# Lab 12 Evidence

**Variant:** 4 (`3 % 12 + 1 = 4`) — `ReviewService` (branch: second review by the same reader; extra requirement: sorting assertion in `@DataJpaTest`).

## 1. Maven Verify Summary

```text
[INFO] Tests run: 1, Failures: 0, Errors: 0, Skipped: 0, Time elapsed: 6.042 s -- in kz.iitu.spring_lab_01.ReviewApiIntegrationTest
[INFO] Tests run: 2, Failures: 0, Errors: 0, Skipped: 0, Time elapsed: 0.337 s -- in kz.iitu.spring_lab_01.repository.ReviewRepositoryTest
[INFO] Tests run: 3, Failures: 0, Errors: 0, Skipped: 0, Time elapsed: 0.453 s -- in kz.iitu.spring_lab_01.web.ReviewControllerTest
[INFO] Tests run: 1, Failures: 0, Errors: 0, Skipped: 0, Time elapsed: 0.871 s -- in kz.iitu.spring_lab_01.SpringLab01ApplicationTests
[INFO] Tests run: 7, Failures: 0, Errors: 0, Skipped: 0, Time elapsed: 0.099 s -- in kz.iitu.spring_lab_01.service.ReviewServiceTest
[INFO] Tests run: 14, Failures: 0, Errors: 0, Skipped: 0
[INFO] BUILD SUCCESS
```

## 2. JaCoCo Coverage — `kz.iitu.spring_lab_01.service`

| Stage | Line Coverage | Branch Coverage |
|---|---|---|
| Before extra test (`4` unit tests in `ReviewServiceTest`) | `89%` (16 / 18) | `60%` (6 / 10) |
| After `blankOrNullCommentDefaultsToNoComment` (`7` executions) | `94%` (17 / 18) | `80%` (8 / 10) |

## 3. Yellow Line Turning Green (`ReviewService.java`)

- **Target line in `ReviewService.create(...)`:**
  ```java
  String normalizedComment = (comment == null || comment.isBlank())
          ? "No comment"
          : comment.trim();
  ```
- **Before (Yellow in JaCoCo):** `2 of 4 branches missed` (and `? "No comment"` highlighted red) — only non-null, non-blank comments (`"  Great sci-fi  "`) were passed, so the `"No comment"` path never executed.
- **Test added:** `ReviewServiceTest#blankOrNullCommentDefaultsToNoComment` (`@ParameterizedTest` with `@NullAndEmptySource` and `@ValueSource(strings = "   ")`).
- **After (Green in JaCoCo):** `All 4 branches covered` — the condition and `? "No comment"` are highlighted green in `target/site/jacoco/kz.iitu.spring_lab_01.service/ReviewService.java.html`.

## 4. Remaining Uncovered Branch

The guard condition `if (rating < 1 || rating > 5)` in `ReviewService.create(...)` is still partially uncovered (yellow: `2 of 4 branches missed`, and `throw new IllegalArgumentException(...)` is red). This branch should be **tested** rather than deleted, because Bean Validation (`@Min(1) @Max(5)`) only protects the HTTP layer (`ReviewController`), whereas `ReviewService` is a domain boundary that can be invoked directly by other services or background jobs.
