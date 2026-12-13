package com.example.review_parser.util;

import jakarta.annotation.PostConstruct;
import jakarta.annotation.PreDestroy;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import java.io.BufferedWriter;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardOpenOption;
import java.time.LocalDateTime;
import java.util.concurrent.BlockingQueue;
import java.util.concurrent.LinkedBlockingQueue;

@Component
public class DaemonLogger {

    private static final Logger log = LoggerFactory.getLogger(DaemonLogger.class);
    private final BlockingQueue<String> queue = new LinkedBlockingQueue<>();
    private volatile boolean running = true;
    private Thread daemonThread;

    @Value("${parser.log-file}")
    private String logFile;

    @PostConstruct
    public void start() {
        daemonThread = new Thread(() -> {
            try (BufferedWriter writer = Files.newBufferedWriter(
                    Path.of(logFile),
                    StandardOpenOption.CREATE, StandardOpenOption.APPEND)) {
                while (running) {
                    String msg = queue.take();
                    writer.write(LocalDateTime.now() + " | " + msg);
                    writer.newLine();
                    writer.flush();
                }
            } catch (Exception e) {
                log.error("DaemonLogger stopped", e);
            }
        }, "daemon-logger");
        daemonThread.setDaemon(true);
        daemonThread.start();
        log.info("DaemonLogger started, writing to {}", logFile);
    }

    public void log(String message) {
        queue.offer(message);
    }

    @PreDestroy
    public void stop() {
        running = false;
        if (daemonThread != null) daemonThread.interrupt();
    }
}