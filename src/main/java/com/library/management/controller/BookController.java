package com.library.management.controller;

import com.library.management.entity.Book;
import com.library.management.repository.BookRepository;
import com.library.management.service.BookSearchService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
public class BookController {

    private final BookRepository bookRepository;
    private final BookSearchService searchService;

    public BookController(BookRepository bookRepository, BookSearchService searchService) {
        this.bookRepository = bookRepository;
        this.searchService = searchService;
    }

    @GetMapping("/books")
    public String books(@RequestParam(defaultValue = "") String title,
                        @RequestParam(defaultValue = "") String author,
                        @RequestParam(defaultValue = "") String category,
                        @RequestParam(defaultValue = "all") String status,
                        @RequestParam(defaultValue = "0") int page,
                        Model model) {
        searchService.populateModel(model, title, author, category, status, page);
        return "books";
    }

    @PostMapping("/books/add")
    public String addBook(@RequestParam String title,
                          @RequestParam String author,
                          @RequestParam(required = false) String category,
                          @RequestParam Double price,
                          @RequestParam(defaultValue = "false") Boolean available,
                          RedirectAttributes ra) {
        Book book = new Book();
        book.setTitle(title);
        book.setAuthor(author);
        book.setCategory(category);
        book.setPrice(price);
        book.setAvailable(available);
        bookRepository.save(book);
        ra.addFlashAttribute("success", "Book added: " + title);
        return "redirect:/books";
    }

    @GetMapping("/books/edit/{id}")
    public String editBookForm(@PathVariable Long id, Model model) {
        Book book = bookRepository.findById(id).orElseThrow();
        model.addAttribute("book", book);
        return "edit-book";
    }

    @PostMapping("/books/edit/{id}")
    public String updateBook(@PathVariable Long id,
                             @RequestParam String title,
                             @RequestParam String author,
                             @RequestParam(required = false) String category,
                             @RequestParam Double price,
                             @RequestParam(defaultValue = "false") Boolean available,
                             RedirectAttributes ra) {
        Book book = bookRepository.findById(id).orElseThrow();
        book.setTitle(title);
        book.setAuthor(author);
        book.setCategory(category);
        book.setPrice(price);
        book.setAvailable(available);
        bookRepository.save(book);
        ra.addFlashAttribute("success", "Book updated: " + title);
        return "redirect:/books";
    }

    @GetMapping("/books/delete/{id}")
    public String deleteBook(@PathVariable Long id, RedirectAttributes ra) {
        Book book = bookRepository.findById(id).orElse(null);
        if (book == null) {
            ra.addFlashAttribute("error", "Book not found.");
        } else if (!Boolean.TRUE.equals(book.getAvailable())) {
            ra.addFlashAttribute("error", "Cannot delete '" + book.getTitle() + "' while it is issued.");
        } else {
            bookRepository.deleteById(id);
            ra.addFlashAttribute("success", "Book deleted.");
        }
        return "redirect:/books";
    }
}
