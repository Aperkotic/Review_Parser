package com.example.review_parser.service;

import com.example.review_parser.dto.CommentDto;
import com.example.review_parser.entity.Review;
import com.example.review_parser.repository.ReviewRepository;
import com.example.review_parser.util.DaemonLogger;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.stereotype.Service;
import org.springframework.web.reactive.function.client.WebClient;

import java.time.LocalDate;
import java.util.List;
import java.util.Random;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ExecutorService;
import java.util.stream.IntStream;

@Service
public class ParserService {

    private static final Logger log = LoggerFactory.getLogger(ParserService.class);
    private final Random random = new Random();

    private final WebClient webClient;
    private final ExecutorService executor;
    private final ReviewRepository repository;
    private final DaemonLogger daemonLogger;

    public ParserService(WebClient.Builder builder,
                         @Qualifier("parserExecutor") ExecutorService executor,
                         ReviewRepository repository,
                         DaemonLogger daemonLogger) {
        this.webClient = builder.baseUrl("https://jsonplaceholder.typicode.com").build();
        this.executor = executor;
        this.repository = repository;
        this.daemonLogger = daemonLogger;
    }

    public CompletableFuture<Integer> parseReviewsAsync(String productUrl) {
        return CompletableFuture.supplyAsync(() -> {
            daemonLogger.log("[START] parsing " + productUrl);
            List<Review> reviews;
            try {
                reviews = webClient.get()
                        .uri("/comments?_limit=10")
                        .retrieve()
                        .bodyToFlux(CommentDto.class)
                        .map(c -> new Review(
                                c.getName(),
                                truncate(c.getBody(), 200),
                                1 + random.nextInt(5),
                                LocalDate.now().minusDays(random.nextInt(30))))
                        .collectList()
                        .block();
            } catch (Exception e) {
                log.warn("WebClient failed ({}), using mock data", e.getMessage());
                reviews = generateMockReviews();
            }
            if (reviews != null && !reviews.isEmpty()) {
                repository.saveAll(reviews);
                daemonLogger.log("[DONE] saved " + reviews.size() + " reviews");
                return reviews.size();
            }
            return 0;
        }, executor);
    }

    private List<Review> generateMockReviews() {
        String[] authors = {"Alice", "Bob", "Carol", "Dave", "Eve"};
        return IntStream.range(0, 5)
                .mapToObj(i -> new Review(authors[i], "Mock review text #" + i,
                        1 + random.nextInt(5), LocalDate.now().minusDays(i)))
                .toList();
    }

    private String truncate(String s, int max) {
        if (s == null) return "";
        return s.length() <= max ? s : s.substring(0, max);
    }
}