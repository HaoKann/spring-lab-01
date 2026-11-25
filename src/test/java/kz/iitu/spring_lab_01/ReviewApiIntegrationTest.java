package kz.iitu.spring_lab_01;

import kz.iitu.spring_lab_01.domain.Review;
import kz.iitu.spring_lab_01.web.CreateReviewRequest;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.context.SpringBootTest.WebEnvironment;
import org.springframework.boot.test.web.client.TestRestTemplate;
import org.springframework.boot.testcontainers.service.connection.ServiceConnection;
import org.springframework.http.HttpStatus;
import org.testcontainers.containers.PostgreSQLContainer;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;

import static org.assertj.core.api.Assertions.assertThat;

@SpringBootTest(webEnvironment = WebEnvironment.RANDOM_PORT)
@Testcontainers
class ReviewApiIntegrationTest {

    @Container
    @ServiceConnection
    static PostgreSQLContainer<?> postgres =
            new PostgreSQLContainer<>("postgres:17-alpine");

    @Autowired TestRestTemplate restTemplate;

    @Test
    void createsThenReadsBackAReviewInRealPostgres() {
        var authClient = restTemplate.withBasicAuth("admin", "admin123");
        var body = new CreateReviewRequest("Dune", "Damir", 5, "Real Postgres test");

        var created = authClient.postForEntity("/api/reviews", body, Review.class);
        assertThat(created.getStatusCode()).isEqualTo(HttpStatus.CREATED);
        assertThat(created.getBody()).isNotNull();
        assertThat(created.getBody().getId()).isNotNull();

        var list = authClient.getForEntity("/api/reviews", Review[].class);
        assertThat(list.getStatusCode()).isEqualTo(HttpStatus.OK);
        assertThat(list.getBody())
                .isNotNull()
                .extracting(Review::getBookTitle)
                .contains("Dune");
    }
}
