package com.library.service;

import com.library.exception.MemberNotFoundException;
import com.library.exception.ResourceInUseException;
import com.library.model.Member;
import com.library.repository.LoanRepository;
import com.library.repository.MemberRepository;
import com.library.web.dto.CreateMemberRequest;
import com.library.web.dto.MemberDto;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

@Service
public class MemberService {

    private final MemberRepository repository;
    private final LoanRepository loanRepository;

    public MemberService(MemberRepository repository, LoanRepository loanRepository) {
        this.repository = repository;
        this.loanRepository = loanRepository;
    }

    public List<MemberDto> findAll() {
        List<MemberDto> result = new ArrayList<>();
        for (Member member : repository.findAll()) {
            result.add(toDto(member));
        }
        return result;
    }

    public MemberDto findById(Long id) {
        return toDto(getMember(id));
    }

    public MemberDto create(CreateMemberRequest request) {
        LocalDate joinedOn = request.joinedOn() != null ? request.joinedOn() : LocalDate.now();
        Member member = new Member(request.name(), request.email(), joinedOn);
        return toDto(repository.save(member));
    }

    public MemberDto update(Long id, CreateMemberRequest request) {
        Member member = getMember(id);
        member.setName(request.name());
        member.setEmail(request.email());
        if (request.joinedOn() != null) {
            member.setJoinedOn(request.joinedOn());
        }
        return toDto(repository.save(member));
    }

    public void delete(Long id) {
        if (!repository.existsById(id)) {
            throw new MemberNotFoundException(id);
        }
        if (loanRepository.existsByMemberId(id)) {
            throw new ResourceInUseException("member " + id + " has loans and cannot be deleted");
        }
        repository.deleteById(id);
    }

    private Member getMember(Long id) {
        Optional<Member> member = repository.findById(id);
        if (member.isEmpty()) {
            throw new MemberNotFoundException(id);
        }
        return member.get();
    }

    private MemberDto toDto(Member member) {
        return new MemberDto(member.getId(), member.getName(), member.getEmail(), member.getJoinedOn());
    }
}
