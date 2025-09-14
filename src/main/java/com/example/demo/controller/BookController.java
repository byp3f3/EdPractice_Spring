package com.example.demo.controller;

import com.example.demo.entity.Book;
import com.example.demo.service.AuthorService;
import com.example.demo.service.BookService;
import com.example.demo.service.GenreService;
import com.example.demo.service.PublisherService;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import javax.validation.Valid;
import java.util.List;
import java.util.Optional;
import java.util.Set;
import java.util.stream.Collectors;

@Controller
@Validated
public class BookController {

    private final BookService bookService;
    private final AuthorService authorService;
    private final GenreService genreService;
    private final PublisherService publisherService;

    public BookController(BookService bookService, AuthorService authorService, GenreService genreService,
                          PublisherService publisherService) {
        this.bookService = bookService;
        this.authorService = authorService;
        this.genreService = genreService;
        this.publisherService = publisherService;
    }

    @GetMapping("/books")
    public String listPage(@RequestParam(value = "q", required = false) String q,
                           @RequestParam(value = "authorId", required = false) Long authorId,
                           @RequestParam(value = "genreId", required = false) Long genreId,
                           @RequestParam(value = "publisherId", required = false) Long publisherId,
                           @RequestParam(value = "yearFrom", required = false) Integer yearFrom,
                           @RequestParam(value = "yearTo", required = false) Integer yearTo,
                           @RequestParam(value = "sort", defaultValue = "title") String sort,
                           @RequestParam(value = "direction", defaultValue = "asc") String direction,
                           @RequestParam(value = "page", defaultValue = "0") int page,
                           @RequestParam(value = "size", defaultValue = "10") int size,
                           Model model) {
        Page<Book> books = bookService.list(q, authorId, genreId, publisherId, yearFrom, yearTo, sort, direction,
                PageRequest.of(page, size));
        model.addAttribute("title", "Книги");
        model.addAttribute("books", books);
        model.addAttribute("q", q);
        model.addAttribute("authorId", authorId);
        model.addAttribute("genreId", genreId);
        model.addAttribute("publisherId", publisherId);
        model.addAttribute("yearFrom", yearFrom);
        model.addAttribute("yearTo", yearTo);
        model.addAttribute("sort", sort);
        model.addAttribute("direction", direction);
        model.addAttribute("authors", authorService.dropdown());
        model.addAttribute("genres", genreService.dropdown());
        model.addAttribute("publishers", publisherService.dropdown());
        return "books/list";
    }

    @GetMapping("/books/create")
    @PreAuthorize("hasAnyRole('LIBRARIAN', 'ADMIN')")
    public String createForm(Model model) {
        model.addAttribute("title", "Добавить книгу");
        model.addAttribute("book", new Book());
        model.addAttribute("authors", authorService.dropdown());
        model.addAttribute("genres", genreService.dropdown());
        model.addAttribute("publishers", publisherService.dropdown());
        return "books/form";
    }

    @PostMapping("/books")
    @PreAuthorize("hasAnyRole('LIBRARIAN', 'ADMIN')")
    public String create(@Valid @ModelAttribute("book") Book book, BindingResult result, Model model,
                         @RequestParam(value = "authorIds", required = false) Set<Long> authorIds,
                         @RequestParam(value = "genreIds", required = false) Set<Long> genreIds) {
        if (result.hasErrors()) {
            model.addAttribute("authors", authorService.dropdown());
            model.addAttribute("genres", genreService.dropdown());
            model.addAttribute("publishers", publisherService.dropdown());
            return "books/form";
        }
        if (authorIds != null) {
            book.setAuthors(authorService.dropdown().stream()
                    .filter(a -> authorIds.contains(a.getId()))
                    .collect(Collectors.toSet()));
        }
        if (genreIds != null) {
            book.setGenres(genreService.dropdown().stream()
                    .filter(g -> genreIds.contains(g.getId()))
                    .collect(Collectors.toSet()));
        }
        bookService.create(book);
        return "redirect:/books";
    }

    @GetMapping("/books/{id}/edit")
    @PreAuthorize("hasAnyRole('LIBRARIAN', 'ADMIN')")
    public String editForm(@PathVariable Long id, Model model) {
        Book book = bookService.getById(id).orElseThrow(() -> new IllegalArgumentException("Книга не найдена"));
        model.addAttribute("title", "Редактировать книгу");
        model.addAttribute("book", book);
        model.addAttribute("authors", authorService.dropdown());
        model.addAttribute("genres", genreService.dropdown());
        model.addAttribute("publishers", publisherService.dropdown());
        return "books/form";
    }

    @PostMapping("/books/{id}")
    @PreAuthorize("hasAnyRole('LIBRARIAN', 'ADMIN')")
    public String update(@PathVariable Long id, @Valid @ModelAttribute("book") Book book, BindingResult result,
                         Model model,
                         @RequestParam(value = "authorIds", required = false) Set<Long> authorIds,
                         @RequestParam(value = "genreIds", required = false) Set<Long> genreIds) {
        if (result.hasErrors()) {
            model.addAttribute("authors", authorService.dropdown());
            model.addAttribute("genres", genreService.dropdown());
            model.addAttribute("publishers", publisherService.dropdown());
            return "books/form";
        }
        if (authorIds != null) {
            book.setAuthors(authorService.dropdown().stream()
                    .filter(a -> authorIds.contains(a.getId()))
                    .collect(Collectors.toSet()));
        }
        if (genreIds != null) {
            book.setGenres(genreService.dropdown().stream()
                    .filter(g -> genreIds.contains(g.getId()))
                    .collect(Collectors.toSet()));
        }
        bookService.update(id, book);
        return "redirect:/books";
    }

    @PostMapping("/books/{id}/delete")
    @PreAuthorize("hasAnyRole('LIBRARIAN', 'ADMIN')")
    public String delete(@PathVariable Long id) {
        bookService.softDelete(id);
        return "redirect:/books";
    }

    @PostMapping("/api/books")
    @ResponseBody
    public Book apiCreate(@Valid @RequestBody Book book) {
        return bookService.create(book);
    }

    @GetMapping("/api/books/{id}")
    @ResponseBody
    public Optional<Book> apiGet(@PathVariable Long id) {
        return bookService.getById(id);
    }

    @PutMapping("/api/books/{id}")
    @ResponseBody
    public Book apiUpdate(@PathVariable Long id, @Valid @RequestBody Book book) {
        return bookService.update(id, book);
    }

    @GetMapping("/api/books")
    @ResponseBody
    public Page<Book> apiList(@RequestParam(value = "q", required = false) String q,
                           @RequestParam(value = "authorId", required = false) Long authorId,
                           @RequestParam(value = "genreId", required = false) Long genreId,
                           @RequestParam(value = "publisherId", required = false) Long publisherId,
                           @RequestParam(value = "yearFrom", required = false) Integer yearFrom,
                           @RequestParam(value = "yearTo", required = false) Integer yearTo,
                           @RequestParam(value = "sort", defaultValue = "title") String sort,
                           @RequestParam(value = "direction", defaultValue = "asc") String direction,
                           Pageable pageable) {
        return bookService.list(q, authorId, genreId, publisherId, yearFrom, yearTo, sort, direction, pageable);
    }

    @GetMapping("/api/books/dropdown")
    @ResponseBody
    public List<Book> apiDropdown() {
        return bookService.dropdown();
    }

    @DeleteMapping("/api/books/{id}")
    @ResponseBody
    public void apiSoftDelete(@PathVariable Long id) {
        bookService.softDelete(id);
    }

    @DeleteMapping("/api/books/{id}/hard")
    @ResponseBody
    public void apiHardDelete(@PathVariable Long id) {
        bookService.hardDelete(id);
    }
}


