package com.example.review_parser.service;

import com.example.review_parser.entity.Review;
import com.example.review_parser.repository.ReviewRepository;
import org.springframework.stereotype.Service;

import java.util.Comparator;
import java.util.List;

@Service
public class AnswerService {

    private final ReviewRepository repository;

    public AnswerService(ReviewRepository repository) {
        this.repository = repository;
    }

    public List<Review> getFiltered(Integer minRating, String author,
                                    String sortBy, int page, int size) {
        List<Review> all = repository.findAll();

        List<Review> filtered = all.parallelStream()
                .filter(r -> minRating == null || (r.getRating() != null && r.getRating() >= minRating))
                .filter(r -> author == null || author.isBlank()
                        || (r.getAuthor() != null && r.getAuthor().toLowerCase().contains(author.toLowerCase())))
                .sorted(comparator(sortBy))
                .toList();

        int from = Math.min(page * size, filtered.size());
        int to = Math.min(from + size, filtered.size());
        return filtered.subList(from, to);
    }

    private Comparator<Review> comparator(String sortBy) {
        if (sortBy == null) sortBy = "date";
        return switch (sortBy) {
            case "rating" -> Comparator.comparing(Review::getRating,
                    Comparator.nullsLast(Comparator.naturalOrder()));
            case "author" -> Comparator.comparing(Review::getAuthor,
                    Comparator.nullsLast(Comparator.naturalOrder()));
            default -> Comparator.comparing(Review::getDate,
                    Comparator.nullsLast(Comparator.naturalOrder()));
        };
    }
}