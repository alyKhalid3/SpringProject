package com.library.service;

import com.library.exception.AuthorNotFoundException;
import com.library.exception.BookNotFoundException;
import com.library.exception.DuplicateIsbnException;
import com.library.exception.ResourceInUseException;
import com.library.model.Author;
import com.library.model.Book;
import com.library.repository.AuthorRepository;
import com.library.repository.BookRepository;
import com.library.repository.LoanRepository;
import com.library.web.dto.BookDto;
import com.library.web.dto.CreateBookRequest;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

@Service
public class BookService {

    private final BookRepository repository;
    private final AuthorRepository authorRepository;
    private final LoanRepository loanRepository;

    public BookService(BookRepository repository, AuthorRepository authorRepository, LoanRepository loanRepository) {
        this.repository = repository;
        this.authorRepository = authorRepository;
        this.loanRepository = loanRepository;
    }

    public List<BookDto> findAll() {
        List<BookDto> result = new ArrayList<>();
        for (Book book : repository.findAll()) {
            result.add(toDto(book));
        }
        return result;
    }

    public BookDto findById(Long id) {
        return toDto(getBook(id));
    }

    public BookDto create(CreateBookRequest request) {
        if (repository.existsByIsbnIgnoreCase(request.isbn())) {
            throw new DuplicateIsbnException(request.isbn());
        }
        Author author = getAuthor(request.authorId());
        Book book = new Book(request.title(), request.isbn(), request.publishedYear(), request.copies(), author);
        return toDto(repository.save(book));
    }

    public BookDto update(Long id, CreateBookRequest request) {
        Book book = getBook(id);
        if (repository.existsByIsbnIgnoreCaseAndIdNot(request.isbn(), id)) {
            throw new DuplicateIsbnException(request.isbn());
        }
        Author author = getAuthor(request.authorId());
        book.setTitle(request.title());
        book.setIsbn(request.isbn());
        book.setPublishedYear(request.publishedYear());
        book.setCopies(request.copies());
        book.setAuthor(author);
        return toDto(repository.save(book));
    }

    public void delete(Long id) {
        if (!repository.existsById(id)) {
            throw new BookNotFoundException(id);
        }
        if (loanRepository.existsByBookId(id)) {
            throw new ResourceInUseException("book " + id + " has loans and cannot be deleted");
        }
        repository.deleteById(id);
    }

    public List<BookDto> findByAuthor(Long authorId) {
        if (!authorRepository.existsById(authorId)) {
            throw new AuthorNotFoundException(authorId);
        }
        List<BookDto> result = new ArrayList<>();
        for (Book book : repository.findByAuthorId(authorId)) {
            result.add(toDto(book));
        }
        return result;
    }

    private Book getBook(Long id) {
        Optional<Book> book = repository.findById(id);
        if (book.isEmpty()) {
            throw new BookNotFoundException(id);
        }
        return book.get();
    }

    private Author getAuthor(Long id) {
        Optional<Author> author = authorRepository.findById(id);
        if (author.isEmpty()) {
            throw new AuthorNotFoundException(id);
        }
        return author.get();
    }

    private BookDto toDto(Book book) {
        return new BookDto(book.getId(), book.getTitle(), book.getIsbn(), book.getPublishedYear(),
                book.getCopies(), book.getAuthor().getId(), book.getAuthor().getName());
    }
}
