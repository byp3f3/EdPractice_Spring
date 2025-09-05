package com.mpt.journal.controller;

import com.mpt.journal.model.SubjectModel;
import com.mpt.journal.service.SubjectService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import java.util.Arrays;
import java.util.List;

@Controller
public class SubjectController {

    @Autowired
    private SubjectService subjectService;

    @GetMapping("/subjects")
    public String getAllSubjects(Model model,
                                 @RequestParam(name = "page", defaultValue = "1") int page,
                                 @RequestParam(name = "size", defaultValue = "10") int size) {
        if (size < 10) size = 10;
        var all = subjectService.findAllSubjects();
        int totalItems = all.size();
        int totalPages = (int) Math.ceil((double) Math.max(totalItems, 1) / size);
        if (page < 1) page = 1;
        if (page > totalPages) page = totalPages;
        int fromIndex = Math.min((page - 1) * size, Math.max(totalItems - 1, 0));
        int toIndex = Math.min(fromIndex + size, totalItems);
        var pageItems = totalItems == 0 ? java.util.List.<com.mpt.journal.model.SubjectModel>of() : all.subList(fromIndex, toIndex);

        model.addAttribute("subjects", pageItems);
        model.addAttribute("page", page);
        model.addAttribute("size", size);
        model.addAttribute("totalPages", totalPages);
        model.addAttribute("totalItems", totalItems);
        return "subjectList";
    }

    @PostMapping("/subjects/add")
    public String addSubject(@RequestParam String title,
                             @RequestParam String description) {
        SubjectModel newSubject = new SubjectModel(0, title, description);
        subjectService.addSubject(newSubject);
        return "redirect:/subjects";
    }

    @PostMapping("/subjects/update")
    public String updateSubject(@RequestParam int id,
                                @RequestParam String title,
                                @RequestParam String description) {
        SubjectModel updatedSubject = new SubjectModel(id, title, description);
        subjectService.updateSubject(updatedSubject);
        return "redirect:/subjects";
    }

    @PostMapping("/subjects/delete")
    public String deleteSubject(@RequestParam int id) {
        subjectService.deleteSubject(id);
        return "redirect:/subjects";
    }

    @PostMapping("/subjects/delete/bulk")
    public String deleteSubjectsBulk(@RequestParam(value = "ids", required = false) List<Integer> ids) {
        if (ids != null && !ids.isEmpty()) {
            subjectService.deleteSubjectsBulk(ids);
        }
        return "redirect:/subjects";
    }

    @GetMapping("/subjects/search")
    public String searchSubjects(@RequestParam("q") String query, Model model,
                                 @RequestParam(name = "page", defaultValue = "1") int page,
                                 @RequestParam(name = "size", defaultValue = "10") int size) {
        if (size < 10) size = 10;
        var all = subjectService.search(query);
        int totalItems = all.size();
        int totalPages = (int) Math.ceil((double) Math.max(totalItems, 1) / size);
        if (page < 1) page = 1;
        if (page > totalPages) page = totalPages;
        int fromIndex = Math.min((page - 1) * size, Math.max(totalItems - 1, 0));
        int toIndex = Math.min(fromIndex + size, totalItems);
        var pageItems = totalItems == 0 ? java.util.List.<com.mpt.journal.model.SubjectModel>of() : all.subList(fromIndex, toIndex);

        model.addAttribute("subjects", pageItems);
        model.addAttribute("page", page);
        model.addAttribute("size", size);
        model.addAttribute("totalPages", totalPages);
        model.addAttribute("totalItems", totalItems);
        return "subjectList";
    }

    @GetMapping("/subjects/filter")
    public String filterSubjects(@RequestParam(required = false) String title,
                                 @RequestParam(required = false) String description,
                                 @RequestParam(required = false) String contains,
                                 Model model,
                                 @RequestParam(name = "page", defaultValue = "1") int page,
                                 @RequestParam(name = "size", defaultValue = "10") int size) {
        if (size < 10) size = 10;
        var all = subjectService.filter(title, description, contains);
        int totalItems = all.size();
        int totalPages = (int) Math.ceil((double) Math.max(totalItems, 1) / size);
        if (page < 1) page = 1;
        if (page > totalPages) page = totalPages;
        int fromIndex = Math.min((page - 1) * size, Math.max(totalItems - 1, 0));
        int toIndex = Math.min(fromIndex + size, totalItems);
        var pageItems = totalItems == 0 ? java.util.List.<com.mpt.journal.model.SubjectModel>of() : all.subList(fromIndex, toIndex);

        model.addAttribute("subjects", pageItems);
        model.addAttribute("page", page);
        model.addAttribute("size", size);
        model.addAttribute("totalPages", totalPages);
        model.addAttribute("totalItems", totalItems);
        return "subjectList";
    }
}


