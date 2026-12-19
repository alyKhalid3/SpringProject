package com.library.exception;

public class DuplicateIsbnException extends RuntimeException {

    public DuplicateIsbnException(String isbn) {
        super("a book with the isbn '" + isbn + "' already exists");
    }
}
