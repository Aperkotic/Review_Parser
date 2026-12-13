package com.example.review_parser.service;

import com.example.review_parser.entity.Review;
import com.example.review_parser.repository.ReviewRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import java.time.LocalDate;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

@SpringBootTest
class AnswerServiceTest {

    @Autowired
    private ReviewRepository repository;

    @Autowired
    private AnswerService answerService;

    @BeforeEach
    void setUp() {
        repository.deleteAll();
        repository.saveAll(List.of(
                new Review("Alice", "Great", 5, LocalDate.now()),
                new Review("Bob", "Okay", 3, LocalDate.now()),
                new Review("Carol", "Bad", 1, LocalDate.now())
        ));
    }

    @Test
    void filterByMinRating() {
        List<Review> result = answerService.getFiltered(4, null, "date", 0, 10);
        assertThat(result).hasSize(1);
        assertThat(result.get(0).getAuthor()).isEqualTo("Alice");
    }

    @Test
    void filterByAuthor() {
        List<Review> result = answerService.getFiltered(null, "bo", "date", 0, 10);
        assertThat(result).hasSize(1);
        assertThat(result.get(0).getAuthor()).isEqualTo("Bob");
    }

    @Test
    void sortByRatingAsc() {
        List<Review> result = answerService.getFiltered(null, null, "rating", 0, 10);
        assertThat(result.get(0).getRating()).isEqualTo(1);
        assertThat(result.get(2).getRating()).isEqualTo(5);
    }

    @Test
    void pagination() {
        List<Review> page0 = answerService.getFiltered(null, null, "rating", 0, 2);
        List<Review> page1 = answerService.getFiltered(null, null, "rating", 1, 2);
        assertThat(page0).hasSize(2);
        assertThat(page1).hasSize(1);
    }
}