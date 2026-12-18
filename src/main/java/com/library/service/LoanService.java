package com.library.service;

import com.library.exception.BookNotAvailableException;
import com.library.exception.BookNotFoundException;
import com.library.exception.DuplicateActiveLoanException;
import com.library.exception.LoanAlreadyReturnedException;
import com.library.exception.LoanNotFoundException;
import com.library.exception.MemberNotFoundException;
import com.library.model.Book;
import com.library.model.Loan;
import com.library.model.Member;
import com.library.repository.BookRepository;
import com.library.repository.LoanRepository;
import com.library.repository.MemberRepository;
import com.library.web.dto.CreateLoanRequest;
import com.library.web.dto.LoanDto;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

@Service
public class LoanService {

    private static final int LOAN_DAYS = 14;

    private final LoanRepository repository;
    private final BookRepository bookRepository;
    private final MemberRepository memberRepository;

    public LoanService(LoanRepository repository, BookRepository bookRepository, MemberRepository memberRepository) {
        this.repository = repository;
        this.bookRepository = bookRepository;
        this.memberRepository = memberRepository;
    }

    public List<LoanDto> findAll() {
        List<LoanDto> result = new ArrayList<>();
        for (Loan loan : repository.findAll()) {
            result.add(toDto(loan));
        }
        return result;
    }

    public LoanDto findById(Long id) {
        return toDto(getLoan(id));
    }

    public LoanDto create(CreateLoanRequest request) {
        Book book = getBook(request.bookId());
        Member member = getMember(request.memberId());

        if (repository.existsByBookIdAndMemberIdAndReturnedFalse(book.getId(), member.getId())) {
            throw new DuplicateActiveLoanException(member.getId(), book.getId());
        }
        long activeLoans = repository.countByBookIdAndReturnedFalse(book.getId());
        if (activeLoans >= book.getCopies()) {
            throw new BookNotAvailableException(book);
        }

        LocalDate today = LocalDate.now();
        Loan loan = new Loan(book, member, today, today.plusDays(LOAN_DAYS), false);
        return toDto(repository.save(loan));
    }

    public LoanDto returnLoan(Long id) {
        Loan loan = getLoan(id);
        if (loan.isReturned()) {
            throw new LoanAlreadyReturnedException(id);
        }
        loan.setReturned(true);
        return toDto(repository.save(loan));
    }

    public void delete(Long id) {
        if (!repository.existsById(id)) {
            throw new LoanNotFoundException(id);
        }
        repository.deleteById(id);
    }

    public List<LoanDto> findByMember(Long memberId) {
        if (!memberRepository.existsById(memberId)) {
            throw new MemberNotFoundException(memberId);
        }
        List<LoanDto> result = new ArrayList<>();
        for (Loan loan : repository.findByMemberId(memberId)) {
            result.add(toDto(loan));
        }
        return result;
    }

    private Loan getLoan(Long id) {
        Optional<Loan> loan = repository.findById(id);
        if (loan.isEmpty()) {
            throw new LoanNotFoundException(id);
        }
        return loan.get();
    }

    private Book getBook(Long id) {
        Optional<Book> book = bookRepository.findById(id);
        if (book.isEmpty()) {
            throw new BookNotFoundException(id);
        }
        return book.get();
    }

    private Member getMember(Long id) {
        Optional<Member> member = memberRepository.findById(id);
        if (member.isEmpty()) {
            throw new MemberNotFoundException(id);
        }
        return member.get();
    }

    private LoanDto toDto(Loan loan) {
        return new LoanDto(loan.getId(), loan.getBook().getId(), loan.getBook().getTitle(),
                loan.getMember().getId(), loan.getMember().getName(),
                loan.getBorrowedOn(), loan.getDueOn(), loan.isReturned());
    }
}
