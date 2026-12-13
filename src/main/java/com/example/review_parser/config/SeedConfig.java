package com.example.review_parser.config;

import com.example.review_parser.entity.Review;
import com.example.review_parser.repository.ReviewRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.time.LocalDate;
import java.util.List;

@Configuration
public class SeedConfig {

    @Bean
    CommandLineRunner seed(ReviewRepository repository) {
        return args -> {
            if (repository.count() == 0) {
                repository.saveAll(List.of(
                        new Review("Alice", "Отличный товар, рекомендую", 5, LocalDate.now().minusDays(1)),
                        new Review("Bob", "Нормально, но дорого", 3, LocalDate.now().minusDays(3)),
                        new Review("Carol", "Полный восторг!", 5, LocalDate.now().minusDays(5)),
                        new Review("Dave", "Не оправдал ожиданий", 2, LocalDate.now().minusDays(7)),
                        new Review("Eve", "Средний вариант", 4, LocalDate.now().minusDays(10))
                ));
            }
        };
    }
}