package com.library.web.dto;

import java.time.LocalDate;

public record MemberDto(
        Long id,
        String name,
        String email,
        LocalDate joinedOn
) {
}
