package kz.iitu.spring_lab_01.service;

import kz.iitu.spring_lab_01.domain.Author;
import kz.iitu.spring_lab_01.repository.AuthorRepository;
import kz.iitu.spring_lab_01.web.AuthorDto;
import kz.iitu.spring_lab_01.web.AuthorUpdateRequest;
import org.springframework.cache.annotation.CacheConfig;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@CacheConfig(cacheNames = "authors")
public class AuthorService {

    private final AuthorRepository authors;

    public AuthorService(AuthorRepository authors) {
        this.authors = authors;
    }

    @Cacheable(key = "#id", unless = "#result == null")
    @Transactional(readOnly = true)
    public AuthorDto byId(long id) {
        return authors.findById(id)
                .map(AuthorDto::from)
                .orElse(null);
    }

    @CacheEvict(key = "#id")
    @Transactional
    public AuthorDto update(long id, AuthorUpdateRequest req) {
        Author author = authors.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Author not found: " + id));
        author.setName(req.name());
        author.setBio(req.bio());
        return AuthorDto.from(authors.save(author));
    }

    @CacheEvict(key = "#id")
    @Transactional
    public void delete(long id) {
        authors.deleteById(id);
    }
}
