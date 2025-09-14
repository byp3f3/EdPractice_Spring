package com.example.demo.controller;

import com.example.demo.entity.Publisher;
import com.example.demo.service.PublisherService;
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
public class PublisherController {

    private final PublisherService publisherService;

    public PublisherController(PublisherService publisherService) {
        this.publisherService = publisherService;
    }

    // HTML pages under /publishers
    @GetMapping("/publishers")
    public String listPage(@RequestParam(value = "q", required = false) String q,
                           @RequestParam(value = "sort", defaultValue = "name") String sort,
                           @RequestParam(value = "direction", defaultValue = "asc") String direction,
                           @RequestParam(value = "page", defaultValue = "0") int page,
                           @RequestParam(value = "size", defaultValue = "10") int size,
                           Model model) {
        Page<Publisher> publishers = publisherService.list(q, sort, direction, PageRequest.of(page, size));
        model.addAttribute("title", "Издательства");
        model.addAttribute("publishers", publishers);
        model.addAttribute("q", q);
        model.addAttribute("sort", sort);
        model.addAttribute("direction", direction);
        return "publishers/list";
    }

    @GetMapping("/publishers/create")
    public String createForm(Model model) {
        model.addAttribute("title", "Добавить издательство");
        model.addAttribute("publisher", new Publisher());
        return "publishers/form";
    }

    @PostMapping("/publishers")
    public String create(@Valid @ModelAttribute("publisher") Publisher publisher) {
        publisherService.create(publisher);
        return "redirect:/publishers";
    }

    @GetMapping("/publishers/{id}/edit")
    public String editForm(@PathVariable Long id, Model model) {
        Publisher publisher = publisherService.getById(id).orElseThrow(() -> new IllegalArgumentException("Издательство не найдено"));
        model.addAttribute("title", "Редактировать издательство");
        model.addAttribute("publisher", publisher);
        return "publishers/form";
    }

    @PostMapping("/publishers/{id}")
    public String update(@PathVariable Long id, @Valid @ModelAttribute("publisher") Publisher publisher) {
        publisherService.update(id, publisher);
        return "redirect:/publishers";
    }

    @PostMapping("/publishers/{id}/delete")
    public String delete(@PathVariable Long id) {
        publisherService.softDelete(id);
        return "redirect:/publishers";
    }

    // JSON API under /api/publishers
    @PostMapping("/api/publishers")
    @ResponseBody
    public Publisher apiCreate(@Valid @RequestBody Publisher publisher) {
        return publisherService.create(publisher);
    }

    @GetMapping("/api/publishers/{id}")
    @ResponseBody
    public Optional<Publisher> apiGet(@PathVariable Long id) {
        return publisherService.getById(id);
    }

    @PutMapping("/api/publishers/{id}")
    @ResponseBody
    public Publisher apiUpdate(@PathVariable Long id, @Valid @RequestBody Publisher publisher) {
        return publisherService.update(id, publisher);
    }

    @GetMapping("/api/publishers")
    @ResponseBody
    public Page<Publisher> apiList(@RequestParam(value = "q", required = false) String q,
                                  @RequestParam(value = "sort", defaultValue = "name") String sort,
                                  @RequestParam(value = "direction", defaultValue = "asc") String direction,
                                  Pageable pageable) {
        return publisherService.list(q, sort, direction, pageable);
    }

    @GetMapping("/api/publishers/dropdown")
    @ResponseBody
    public List<Publisher> dropdown() {
        return publisherService.dropdown();
    }

    @DeleteMapping("/api/publishers/{id}")
    @ResponseBody
    public void apiSoftDelete(@PathVariable Long id) {
        publisherService.softDelete(id);
    }

    @DeleteMapping("/api/publishers/{id}/hard")
    @ResponseBody
    public void apiHardDelete(@PathVariable Long id) {
        publisherService.hardDelete(id);
    }
}


