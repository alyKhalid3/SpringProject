package com.library.web;

import com.library.service.AuthorService;
import com.library.service.BookService;
import com.library.web.dto.AuthorDto;
import com.library.web.dto.BookDto;
import com.library.web.dto.CreateAuthorRequest;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import java.net.URI;
import java.util.List;

@RestController
@RequestMapping("/api/authors")
public class AuthorController {

    private final AuthorService service;
    private final BookService bookService;

    public AuthorController(AuthorService service, BookService bookService) {
        this.service = service;
        this.bookService = bookService;
    }

    @GetMapping
    public List<AuthorDto> findAll() {
        return service.findAll();
    }

    @GetMapping("/{id}")
    public AuthorDto findById(@PathVariable Long id) {
        return service.findById(id);
    }

    @PostMapping
    public ResponseEntity<AuthorDto> create(@Valid @RequestBody CreateAuthorRequest request) {
        AuthorDto created = service.create(request);
        return ResponseEntity
                .created(URI.create("/api/authors/" + created.id()))
                .body(created);
    }

    @PutMapping("/{id}")
    public AuthorDto update(@PathVariable Long id, @Valid @RequestBody CreateAuthorRequest request) {
        return service.update(id, request);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@PathVariable Long id) {
        service.delete(id);
    }

    @GetMapping("/{id}/books")
    public List<BookDto> findBooks(@PathVariable Long id) {
        return bookService.findByAuthor(id);
    }
}
