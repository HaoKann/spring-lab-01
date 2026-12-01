package kz.iitu.spring_lab_01.service;

import kz.iitu.spring_lab_01.repository.LoanRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;

@Component
public class OverdueMarkingJob {

    private static final Logger log = LoggerFactory.getLogger(OverdueMarkingJob.class);
    private final LoanRepository loans;

    public OverdueMarkingJob(LoanRepository loans) {
        this.loans = loans;
    }

    @Scheduled(cron = "${app.scheduling.overdue-cron:0 0 2 * * *}", zone = "Asia/Almaty")
    @Transactional
    public void markOverdueLoans() {
        int updated = loans.markOverdue(LocalDate.now());
        log.info("Nightly overdue marking: marked {} loans as overdue (thread {})",
                updated, Thread.currentThread().getName());
    }
}
