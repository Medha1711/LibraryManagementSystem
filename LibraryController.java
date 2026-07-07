package com.library.controller;

import com.library.service.LibraryService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

@Controller
@RequestMapping("/")
public class LibraryController {

    private final LibraryService libraryService;

    public LibraryController(LibraryService libraryService) {
        this.libraryService = libraryService;
    }

    @GetMapping
    public String viewDashboard(@RequestParam(value = "search", required = false) String search, Model model) {
        model.addAttribute("books", libraryService.searchBooks(search));
        model.addAttribute("members", libraryService.getAllMembers());
        model.addAttribute("loans", libraryService.getActiveLoans());
        return "dashboard";
    }

    @PostMapping("/issue")
    public String checkout(@RequestParam Long bookId, @RequestParam Long memberId) {
        try {
            libraryService.issueBook(bookId, memberId);
        } catch (Exception e) {
            return "redirect:/?error=" + e.getMessage();
        }
        return "redirect:/";
    }

    @PostMapping("/return")
    public String checkin(@RequestParam Long recordId) {
        libraryService.returnBook(recordId);
        return "redirect:/";
    }
}