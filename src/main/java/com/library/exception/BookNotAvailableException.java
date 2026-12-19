package com.library.exception;

import com.library.model.Book;

public class BookNotAvailableException extends RuntimeException {

    public BookNotAvailableException(Book book) {
        super("all " + book.getCopies() + " copies of '" + book.getTitle() + "' are currently on loan");
    }
}
