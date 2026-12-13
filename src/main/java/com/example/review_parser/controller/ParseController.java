package com.example.review_parser.controller;

import com.example.review_parser.dto.ParseRequest;
import com.example.review_parser.service.ParserService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Map;
import java.util.concurrent.CompletableFuture;

@RestController
@RequestMapping("/api")
public class ParseController {

    private final ParserService parserService;

    public ParseController(ParserService parserService) {
        this.parserService = parserService;
    }

    @PostMapping("/parse")
    public CompletableFuture<ResponseEntity<Map<String, Object>>> parse(@RequestBody ParseRequest req) {
        return parserService.parseReviewsAsync(req.getUrl())
                .thenApply(n -> ResponseEntity.accepted()
                        .body(Map.of("status", "accepted", "saved", n, "url", req.getUrl())));
    }
}