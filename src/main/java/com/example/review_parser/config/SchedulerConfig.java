package com.example.review_parser.config;

import com.example.review_parser.service.ParserService;
import org.springframework.context.annotation.Configuration;
import org.springframework.scheduling.annotation.EnableScheduling;
import org.springframework.scheduling.annotation.Scheduled;

@Configuration
@EnableScheduling
public class SchedulerConfig {

    private final ParserService parserService;

    public SchedulerConfig(ParserService parserService) {
        this.parserService = parserService;
    }

    @Scheduled(fixedRate = 60_000L, initialDelay = 10_000L)
    public void scheduleParsing() {
        parserService.parseReviewsAsync("https://scheduled.example.com/product/auto");
    }
}