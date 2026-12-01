package kz.iitu.spring_lab_01.repository;

import kz.iitu.spring_lab_01.domain.MemberAccount;
import org.springframework.data.jpa.repository.JpaRepository;

public interface MemberAccountRepository extends JpaRepository<MemberAccount, Long> {
}
