package kz.iitu.spring_lab_01.service;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;

import java.time.Duration;
import java.util.concurrent.CompletableFuture;

@Service
public class WelcomeEmailService {

    private static final Logger log = LoggerFactory.getLogger(WelcomeEmailService.class);

    @Async
    public CompletableFuture<Void> sendWelcomeEmail(long memberId) {
        log.info("Sending welcome e-mail for member {} on thread {}",
                memberId, Thread.currentThread().getName());
        try {
            Thread.sleep(Duration.ofSeconds(2));
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
        log.info("Finished welcome e-mail for member {} on thread {}",
                memberId, Thread.currentThread().getName());
        return CompletableFuture.completedFuture(null);
    }
}
