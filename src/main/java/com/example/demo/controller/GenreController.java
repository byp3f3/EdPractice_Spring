package com.example.demo.controller;

import com.example.demo.entity.Genre;
import com.example.demo.service.GenreService;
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
public class GenreController {

    private final GenreService genreService;

    public GenreController(GenreService genreService) {
        this.genreService = genreService;
    }

    // HTML pages under /genres
    @GetMapping("/genres")
    public String listPage(@RequestParam(value = "q", required = false) String q,
                           @RequestParam(value = "sort", defaultValue = "name") String sort,
                           @RequestParam(value = "direction", defaultValue = "asc") String direction,
                           @RequestParam(value = "page", defaultValue = "0") int page,
                           @RequestParam(value = "size", defaultValue = "10") int size,
                           Model model) {
        Page<Genre> genres = genreService.list(q, sort, direction, PageRequest.of(page, size));
        model.addAttribute("title", "Жанры");
        model.addAttribute("genres", genres);
        model.addAttribute("q", q);
        model.addAttribute("sort", sort);
        model.addAttribute("direction", direction);
        return "genres/list";
    }

    @GetMapping("/genres/create")
    public String createForm(Model model) {
        model.addAttribute("title", "Добавить жанр");
        model.addAttribute("genre", new Genre());
        return "genres/form";
    }

    @PostMapping("/genres")
    public String create(@Valid @ModelAttribute("genre") Genre genre) {
        genreService.create(genre);
        return "redirect:/genres";
    }

    @GetMapping("/genres/{id}/edit")
    public String editForm(@PathVariable Long id, Model model) {
        Genre genre = genreService.getById(id).orElseThrow(() -> new IllegalArgumentException("Жанр не найден"));
        model.addAttribute("title", "Редактировать жанр");
        model.addAttribute("genre", genre);
        return "genres/form";
    }

    @PostMapping("/genres/{id}")
    public String update(@PathVariable Long id, @Valid @ModelAttribute("genre") Genre genre) {
        genreService.update(id, genre);
        return "redirect:/genres";
    }

    @PostMapping("/genres/{id}/delete")
    public String delete(@PathVariable Long id) {
        genreService.softDelete(id);
        return "redirect:/genres";
    }

    // JSON API under /api/genres
    @PostMapping("/api/genres")
    @ResponseBody
    public Genre apiCreate(@Valid @RequestBody Genre genre) {
        return genreService.create(genre);
    }

    @GetMapping("/api/genres/{id}")
    @ResponseBody
    public Optional<Genre> apiGet(@PathVariable Long id) {
        return genreService.getById(id);
    }

    @PutMapping("/api/genres/{id}")
    @ResponseBody
    public Genre apiUpdate(@PathVariable Long id, @Valid @RequestBody Genre genre) {
        return genreService.update(id, genre);
    }

    @GetMapping("/api/genres")
    @ResponseBody
    public Page<Genre> apiList(@RequestParam(value = "q", required = false) String q,
                              @RequestParam(value = "sort", defaultValue = "name") String sort,
                              @RequestParam(value = "direction", defaultValue = "asc") String direction,
                              Pageable pageable) {
        return genreService.list(q, sort, direction, pageable);
    }

    @GetMapping("/api/genres/dropdown")
    @ResponseBody
    public List<Genre> dropdown() {
        return genreService.dropdown();
    }

    @DeleteMapping("/api/genres/{id}")
    @ResponseBody
    public void apiSoftDelete(@PathVariable Long id) {
        genreService.softDelete(id);
    }

    @DeleteMapping("/api/genres/{id}/hard")
    @ResponseBody
    public void apiHardDelete(@PathVariable Long id) {
        genreService.hardDelete(id);
    }
}


