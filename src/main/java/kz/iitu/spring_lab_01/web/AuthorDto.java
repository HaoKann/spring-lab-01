package kz.iitu.spring_lab_01.web;

import kz.iitu.spring_lab_01.domain.Author;

public record AuthorDto(Long id, String name, String bio) {
    public static AuthorDto from(Author a) {
        return new AuthorDto(a.getId(), a.getName(), a.getBio());
    }
}
