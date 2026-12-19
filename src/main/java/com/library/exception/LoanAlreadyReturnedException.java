package com.library.exception;

public class LoanAlreadyReturnedException extends RuntimeException {

    public LoanAlreadyReturnedException(Long id) {
        super("loan " + id + " has already been returned");
    }
}
