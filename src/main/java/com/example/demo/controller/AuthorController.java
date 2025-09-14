package com.example.demo.controller;

import com.example.demo.entity.Author;
import com.example.demo.service.AuthorService;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import javax.validation.Valid;
import java.util.List;
import java.util.Optional;

@Controller
@Validated
@PreAuthorize("hasAnyRole('LIBRARIAN', 'ADMIN')")
public class AuthorController {

    private final AuthorService authorService;

    public AuthorController(AuthorService authorService) {
        this.authorService = authorService;
    }

    // HTML pages under /authors
    @GetMapping("/authors")
    public String listPage(@RequestParam(value = "q", required = false) String q,
                           @RequestParam(value = "page", defaultValue = "0") int page,
                           @RequestParam(value = "size", defaultValue = "10") int size,
                           @RequestParam(value = "sort", defaultValue = "lastName") String sort,
                           @RequestParam(value = "direction", defaultValue = "asc") String direction,
                           Model model) {
        Page<Author> authors = authorService.list(q, sort, direction, PageRequest.of(page, size));
        model.addAttribute("title", "Авторы");
        model.addAttribute("authors", authors);
        model.addAttribute("q", q);
        model.addAttribute("sort", sort);
        model.addAttribute("direction", direction);
        return "authors/list";
    }

    @GetMapping("/authors/create")
    public String createForm(Model model) {
        model.addAttribute("title", "Добавить автора");
        model.addAttribute("author", new Author());
        return "authors/form";
    }

    @PostMapping("/authors")
    public String create(@Valid @ModelAttribute("author") Author author) {
        authorService.create(author);
        return "redirect:/authors";
        }

    @GetMapping("/authors/{id}/edit")
    public String editForm(@PathVariable Long id, Model model) {
        Author author = authorService.getById(id).orElseThrow(() -> new IllegalArgumentException("Автор не найден"));
        model.addAttribute("title", "Редактировать автора");
        model.addAttribute("author", author);
        return "authors/form";
    }

    @PostMapping("/authors/{id}")
    public String update(@PathVariable Long id, @Valid @ModelAttribute("author") Author author) {
        authorService.update(id, author);
        return "redirect:/authors";
    }

    @PostMapping("/authors/{id}/delete")
    public String delete(@PathVariable Long id) {
        authorService.softDelete(id);
        return "redirect:/authors";
    }

    // JSON API under /api/authors
    @PostMapping("/api/authors")
    @ResponseBody
    public Author apiCreate(@Valid @RequestBody Author author) {
        return authorService.create(author);
    }

    @GetMapping("/api/authors/{id}")
    @ResponseBody
    public Optional<Author> apiGet(@PathVariable Long id) {
        return authorService.getById(id);
    }

    @PutMapping("/api/authors/{id}")
    @ResponseBody
    public Author apiUpdate(@PathVariable Long id, @Valid @RequestBody Author author) {
        return authorService.update(id, author);
    }

    @GetMapping("/api/authors")
    @ResponseBody
    public Page<Author> apiList(@RequestParam(value = "q", required = false) String q,
                               @RequestParam(value = "sort", defaultValue = "lastName") String sort,
                               @RequestParam(value = "direction", defaultValue = "asc") String direction,
                               Pageable pageable) {
        return authorService.list(q, sort, direction, pageable);
    }

    @GetMapping("/api/authors/dropdown")
    @ResponseBody
    public List<Author> dropdown() {
        return authorService.dropdown();
    }

    @DeleteMapping("/api/authors/{id}")
    @ResponseBody
    public void apiSoftDelete(@PathVariable Long id) {
        authorService.softDelete(id);
    }

    @DeleteMapping("/api/authors/{id}/hard")
    @ResponseBody
    public void apiHardDelete(@PathVariable Long id) {
        authorService.hardDelete(id);
    }
}


