package com.library.management.controller;

import com.library.management.service.BookSearchService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;

@Controller
public class SearchBookController {

    private final BookSearchService searchService;

    public SearchBookController(BookSearchService searchService) {
        this.searchService = searchService;
    }

    @GetMapping("/search-book")
    public String search(@RequestParam(defaultValue = "") String title,
                         @RequestParam(defaultValue = "") String author,
                         @RequestParam(defaultValue = "") String category,
                         @RequestParam(defaultValue = "all") String status,
                         @RequestParam(defaultValue = "0") int page,
                         Model model) {
        searchService.populateModel(model, title, author, category, status, page);
        return "search-book";
    }
}
