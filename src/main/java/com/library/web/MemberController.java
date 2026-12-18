package com.library.web;

import com.library.service.LoanService;
import com.library.service.MemberService;
import com.library.web.dto.CreateMemberRequest;
import com.library.web.dto.LoanDto;
import com.library.web.dto.MemberDto;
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
@RequestMapping("/api/members")
public class MemberController {

    private final MemberService service;
    private final LoanService loanService;

    public MemberController(MemberService service, LoanService loanService) {
        this.service = service;
        this.loanService = loanService;
    }

    @GetMapping
    public List<MemberDto> findAll() {
        return service.findAll();
    }

    @GetMapping("/{id}")
    public MemberDto findById(@PathVariable Long id) {
        return service.findById(id);
    }

    @PostMapping
    public ResponseEntity<MemberDto> create(@Valid @RequestBody CreateMemberRequest request) {
        MemberDto created = service.create(request);
        return ResponseEntity
                .created(URI.create("/api/members/" + created.id()))
                .body(created);
    }

    @PutMapping("/{id}")
    public MemberDto update(@PathVariable Long id, @Valid @RequestBody CreateMemberRequest request) {
        return service.update(id, request);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@PathVariable Long id) {
        service.delete(id);
    }

    @GetMapping("/{id}/loans")
    public List<LoanDto> findLoans(@PathVariable Long id) {
        return loanService.findByMember(id);
    }
}
