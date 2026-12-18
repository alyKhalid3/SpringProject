package com.library.exception;

public class DuplicateActiveLoanException extends RuntimeException {

    public DuplicateActiveLoanException(Long memberId, Long bookId) {
        super("member " + memberId + " already has an active loan for book " + bookId);
    }
}
