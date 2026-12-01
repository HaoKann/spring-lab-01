package kz.iitu.spring_lab_01.service;

import kz.iitu.spring_lab_01.domain.MemberAccount;
import kz.iitu.spring_lab_01.repository.MemberAccountRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;

import java.time.Duration;
import java.util.concurrent.CompletableFuture;

@Service
public class SignupService {

    private static final Logger log = LoggerFactory.getLogger(SignupService.class);

    private final MemberAccountRepository members;
    private final WelcomeEmailService welcomeEmailService;

    public SignupService(MemberAccountRepository members, WelcomeEmailService welcomeEmailService) {
        this.members = members;
        this.welcomeEmailService = welcomeEmailService;
    }

    public Long signup(String email, String fullName) {
        MemberAccount saved = members.save(new MemberAccount(email, fullName));
        log.info("Signed up member {} on thread {}", saved.getId(), Thread.currentThread().getName());
        welcomeEmailService.sendWelcomeEmail(saved.getId());
        return saved.getId();
    }

    // Намеренная поломка (self-invocation): вызов внутри того же класса обходит Spring-прокси
    public Long signupWithSelfInvocation(String email, String fullName) {
        MemberAccount saved = members.save(new MemberAccount(email, fullName));
        log.info("[SELF-INVOCATION] Signed up member {} on thread {}",
                saved.getId(), Thread.currentThread().getName());
        this.sendWelcomeEmailDirectly(saved.getId());
        return saved.getId();
    }

    @Async
    public CompletableFuture<Void> sendWelcomeEmailDirectly(long memberId) {
        log.info("[SELF-INVOCATION] Sending welcome e-mail for member {} on thread {}",
                memberId, Thread.currentThread().getName());
        try {
            Thread.sleep(Duration.ofSeconds(2));
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
        return CompletableFuture.completedFuture(null);
    }
}
