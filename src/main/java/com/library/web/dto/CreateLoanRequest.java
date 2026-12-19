package com.library.web.dto;

import jakarta.validation.constraints.NotNull;

public record CreateLoanRequest(

        @NotNull(message = "bookId is required")
        Long bookId,

        @NotNull(message = "memberId is required")
        Long memberId
) {
}
