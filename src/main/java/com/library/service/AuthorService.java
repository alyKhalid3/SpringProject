package com.library.service;

import com.library.exception.AuthorNotFoundException;
import com.library.exception.ResourceInUseException;
import com.library.model.Author;
import com.library.repository.AuthorRepository;
import com.library.repository.BookRepository;
import com.library.web.dto.AuthorDto;
import com.library.web.dto.CreateAuthorRequest;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

@Service
public class AuthorService {

    private final AuthorRepository repository;
    private final BookRepository bookRepository;

    public AuthorService(AuthorRepository repository, BookRepository bookRepository) {
        this.repository = repository;
        this.bookRepository = bookRepository;
    }

    public List<AuthorDto> findAll() {
        List<AuthorDto> result = new ArrayList<>();
        for (Author author : repository.findAll()) {
            result.add(toDto(author));
        }
        return result;
    }

    public AuthorDto findById(Long id) {
        return toDto(getAuthor(id));
    }

    public AuthorDto create(CreateAuthorRequest request) {
        Author author = new Author(request.name(), request.country());
        return toDto(repository.save(author));
    }

    public AuthorDto update(Long id, CreateAuthorRequest request) {
        Author author = getAuthor(id);
        author.setName(request.name());
        author.setCountry(request.country());
        return toDto(repository.save(author));
    }

    public void delete(Long id) {
        if (!repository.existsById(id)) {
            throw new AuthorNotFoundException(id);
        }
        if (bookRepository.existsByAuthorId(id)) {
            throw new ResourceInUseException("author " + id + " still has books and cannot be deleted");
        }
        repository.deleteById(id);
    }

    private Author getAuthor(Long id) {
        Optional<Author> author = repository.findById(id);
        if (author.isEmpty()) {
            throw new AuthorNotFoundException(id);
        }
        return author.get();
    }

    private AuthorDto toDto(Author author) {
        return new AuthorDto(author.getId(), author.getName(), author.getCountry());
    }
}
