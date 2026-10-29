package kz.iitu.spring_lab_01.banking;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.math.BigDecimal;

@Service
public class BankTransferService {

    private final AccountRepository repository;
    private final AuditService auditService;

    public BankTransferService(AccountRepository repository, AuditService auditService) {
        this.repository = repository;
        this.auditService = auditService;
    }

    @Transactional
    public void transfer(Long fromId, Long toId, BigDecimal amount) {
        Account from = repository.findById(fromId)
                .orElseThrow(() -> new IllegalArgumentException("Sender account not found"));
        Account to = repository.findById(toId)
                .orElseThrow(() -> new IllegalArgumentException("Receiver account not found"));

        from.debit(amount);
        to.credit(amount);

        repository.save(from);
        repository.save(to);

        auditService.logAudit("Transfer " + amount + " from ID:" + fromId + " to ID:" + toId);

    }
}
