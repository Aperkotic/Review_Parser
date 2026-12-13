package com.example.review_parser.controller;

import com.example.review_parser.entity.Review;
import com.example.review_parser.service.AnswerService;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api")

public class ReviewController {

    private final AnswerService answerService;

    public ReviewController(AnswerService answerService) {
        this.answerService = answerService;
    }

    @GetMapping("/answer")
    public List<Review> answer(
            @RequestParam(required = false) Integer minRating,
            @RequestParam(required = false) String author,
            @RequestParam(defaultValue = "date") String sortBy,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {
        return answerService.getFiltered(minRating, author, sortBy, page, size);
    }
}