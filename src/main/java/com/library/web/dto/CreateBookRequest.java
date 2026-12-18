package com.library.web.dto;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public record CreateBookRequest(

        @NotBlank(message = "title is required")
        @Size(max = 255, message = "title must be at most 255 characters")
        String title,

        @NotBlank(message = "isbn is required")
        @Size(max = 20, message = "isbn must be at most 20 characters")
        String isbn,

        @NotNull(message = "publishedYear is required")
        @Min(value = 1450, message = "publishedYear must be between 1450 and 2100")
        @Max(value = 2100, message = "publishedYear must be between 1450 and 2100")
        Integer publishedYear,

        @NotNull(message = "copies is required")
        @Min(value = 1, message = "copies must be at least 1")
        Integer copies,

        @NotNull(message = "authorId is required")
        Long authorId
) {
}
