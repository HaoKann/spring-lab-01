package kz.iitu.spring_lab_01.repository;

import kz.iitu.spring_lab_01.domain.Author;
import org.springframework.data.jpa.repository.JpaRepository;

public interface AuthorRepository extends JpaRepository<Author, Long> {
}
