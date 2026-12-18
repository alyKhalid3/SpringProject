package com.library.web.dto;

public record BookDto(
        Long id,
        String title,
        String isbn,
        int publishedYear,
        int copies,
        Long authorId,
        String authorName
) {
}
