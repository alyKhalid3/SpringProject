package com.library.web.dto;

import java.time.LocalDate;

public record LoanDto(
        Long id,
        Long bookId,
        String bookTitle,
        Long memberId,
        String memberName,
        LocalDate borrowedOn,
        LocalDate dueOn,
        boolean returned
) {
}
