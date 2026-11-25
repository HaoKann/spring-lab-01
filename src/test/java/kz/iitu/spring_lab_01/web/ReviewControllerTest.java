package kz.iitu.spring_lab_01.web;

import kz.iitu.spring_lab_01.config.SecurityConfiguration;
import kz.iitu.spring_lab_01.domain.Review;
import kz.iitu.spring_lab_01.service.ReviewNotFoundException;
import kz.iitu.spring_lab_01.service.ReviewService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import static org.mockito.BDDMockito.given;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(ReviewController.class)
@Import(SecurityConfiguration.class)
class ReviewControllerTest {

    @Autowired MockMvc mockMvc;
    @MockitoBean ReviewService service;

    @Test
    @WithMockUser
    void existingReviewReturns200WithJsonContract() throws Exception {
        given(service.byId(1L))
                .willReturn(new Review(1L, "Dune", "Damir", 5, "Great"));

        mockMvc.perform(get("/api/reviews/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.bookTitle").value("Dune"))
                .andExpect(jsonPath("$.rating").value(5));
    }

    @Test
    @WithMockUser
    void missingReviewReturns404WithProblemDetail() throws Exception {
        given(service.byId(7L)).willThrow(new ReviewNotFoundException(7L));

        mockMvc.perform(get("/api/reviews/7"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.detail").value("Review 7 not found"));
    }

    @Test
    @WithMockUser
    void invalidPostBodyReturns400() throws Exception {
        mockMvc.perform(post("/api/reviews")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"bookTitle":"","reader":"","rating":10,"comment":"bad"}
                                """))
                .andExpect(status().isBadRequest());
    }
}
