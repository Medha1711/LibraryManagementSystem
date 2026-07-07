package com.library.service;

import com.library.model.*;
import com.library.repository.*;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.List;

@Service
public class LibraryService {

    private final BookRepository bookRepository;
    private final IssueRecordRepository issueRepository;
    private final MemberRepository memberRepository;
    
    // Daily fine rate tariff configuration ($C_day)
    private static final double DAILY_RATE = 2.00; 

    public LibraryService(BookRepository bookRepository, IssueRecordRepository issueRepository, MemberRepository memberRepository) {
        this.bookRepository = bookRepository;
        this.issueRepository = issueRepository;
        this.memberRepository = memberRepository;
    }

    public List<Book> searchBooks(String query) {
        if (query == null || query.isBlank()) return bookRepository.findAll();
        return bookRepository.findByTitleContainingIgnoreCaseOrAuthorContainingIgnoreCase(query, query);
    }

    @Transactional
    public IssueRecord issueBook(Long bookId, Long memberId) {
        Book book = bookRepository.findById(bookId).orElseThrow(() -> new IllegalArgumentException("Book not found"));
        Member member = memberRepository.findById(memberId).orElseThrow(() -> new IllegalArgumentException("Member not found"));

        // Availability checking constraint logic
        if (book.getAvailableCopies() <= 0) {
            throw new IllegalStateException("Book is currently out of stock!");
        }

        book.setAvailableCopies(book.getAvailableCopies() - 1);
        bookRepository.save(book);

        IssueRecord record = new IssueRecord();
        record.setBook(book);
        record.setMember(member);
        record.setIssueDate(LocalDate.now());
        record.setDueDate(LocalDate.now().plusDays(14)); // 2-week deadline window
        return issueRepository.save(record);
    }

    @Transactional
    public IssueRecord returnBook(Long recordId) {
        IssueRecord record = issueRepository.findById(recordId).orElseThrow(() -> new IllegalArgumentException("Record missing"));
        if (record.getReturnDate() != null) throw new IllegalStateException("Book already returned");

        Book book = record.getBook();
        book.setAvailableCopies(book.getAvailableCopies() + 1);
        bookRepository.save(book);

        record.setReturnDate(LocalDate.now());
        
        // Fine Formula execution: F = max(0, D_actual - D_due) * C_day
        long overdueDays = ChronoUnit.DAYS.between(record.getDueDate(), record.getReturnDate());
        double calculatedFine = Math.max(0, overdueDays) * DAILY_RATE;
        record.setFine(calculatedFine);

        return issueRepository.save(record);
    }

    public List<IssueRecord> getActiveLoans() { return issueRepository.findAll(); }
    public List<Member> getAllMembers() { return memberRepository.findAll(); }
    public void saveBook(Book b) { bookRepository.save(b); }
    public void saveMember(Member m) { memberRepository.save(m); }
}