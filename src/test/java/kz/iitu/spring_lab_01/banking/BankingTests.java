package kz.iitu.spring_lab_01.banking;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.orm.ObjectOptimisticLockingFailureException;

import java.math.BigDecimal;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest
public class BankingTests {

    @Autowired
    private BankTransferService transferService;

    @Autowired
    private AccountRepository repository;

    @Test
    void testSuccessfulTransferAndAudit() {
        // Запоминаем изначальные балансы (ID 1 - Alice, ID 2 - Bob)
        BigDecimal initialAlice = repository.findById(1L).orElseThrow().getBalance();
        BigDecimal initialBob = repository.findById(2L).orElseThrow().getBalance();

        // Переводим 100 от Алисы Бобу
        BigDecimal transferAmount = new BigDecimal("100.00");
        transferService.transfer(1L, 2L, transferAmount);

        // Проверяем новые балансы
        BigDecimal newAlice = repository.findById(1L).orElseThrow().getBalance();
        BigDecimal newBob = repository.findById(2L).orElseThrow().getBalance();

        // Сравниваем разницу (0 означает, что значения равны)
        assertEquals(0, initialAlice.subtract(transferAmount).compareTo(newAlice));
        assertEquals(0, initialBob.add(transferAmount).compareTo(newBob));

        System.out.println("SUCCESSFUL TRANSFER TEST PASSED");
    }

    @Test
    void testTransferRollbackOnInsufficientFunds() {
        // Task A: Проверка отката транзакции
        BigDecimal initialAlice = repository.findById(1L).orElseThrow().getBalance();
        BigDecimal initialBob = repository.findById(2L).orElseThrow().getBalance();

        // Пытаемся перевести слишком много денег (вызовет IllegalStateException в debit)
        assertThrows(IllegalStateException.class, () -> {
            transferService.transfer(1L, 2L, new BigDecimal("99999.00"));
        });

        // Проверяем, что балансы не изменились (транзакция откатилась)
        BigDecimal finalAlice = repository.findById(1L).orElseThrow().getBalance();
        BigDecimal finalBob = repository.findById(2L).orElseThrow().getBalance();

        assertEquals(0, initialAlice.compareTo(finalAlice));
        assertEquals(0, initialBob.compareTo(finalBob));

        System.out.println("ROLLBACK TEST PASSED");
    }

    @Test
    void testOptimisticLockingConflict() {
        // Task D: Имитируем параллельное обновление (Optimistic locking)
        Account copy1 = repository.findById(1L).orElseThrow();
        Account copy2 = repository.findById(1L).orElseThrow();

        // Первая "параллельная" операция успешно обновляет баланс и сохраняет в БД
        copy1.debit(new BigDecimal("10.00"));
        repository.save(copy1);

        // Вторая операция пытается сохранить устаревшую копию (со старым значением поля version)
        copy2.debit(new BigDecimal("20.00"));

        // Ожидаем исключение конфликта версий
        assertThrows(ObjectOptimisticLockingFailureException.class, () -> {
            repository.save(copy2);
        });

        System.out.println("OPTIMISTIC LOCKING TEST PASSED");
    }
}
