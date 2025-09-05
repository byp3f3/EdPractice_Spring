package com.mpt.journal.controller;

import com.mpt.journal.model.TeacherModel;
import com.mpt.journal.service.TeacherService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import java.util.Arrays;
import java.util.List;

@Controller
public class TeacherController {

    @Autowired
    private TeacherService teacherService;

    @GetMapping("/teachers")
    public String getAllTeachers(Model model,
                                 @RequestParam(name = "page", defaultValue = "1") int page,
                                 @RequestParam(name = "size", defaultValue = "10") int size) {
        if (size < 10) size = 10;
        var all = teacherService.findAllTeachers();
        int totalItems = all.size();
        int totalPages = (int) Math.ceil((double) Math.max(totalItems, 1) / size);
        if (page < 1) page = 1;
        if (page > totalPages) page = totalPages;
        int fromIndex = Math.min((page - 1) * size, Math.max(totalItems - 1, 0));
        int toIndex = Math.min(fromIndex + size, totalItems);
        var pageItems = totalItems == 0 ? java.util.List.<com.mpt.journal.model.TeacherModel>of() : all.subList(fromIndex, toIndex);

        model.addAttribute("teachers", pageItems);
        model.addAttribute("page", page);
        model.addAttribute("size", size);
        model.addAttribute("totalPages", totalPages);
        model.addAttribute("totalItems", totalItems);
        return "teacherList";
    }

    @PostMapping("/teachers/add")
    public String addTeacher(@RequestParam String name,
                             @RequestParam String lastName,
                             @RequestParam String middleName) {
        TeacherModel newTeacher = new TeacherModel(0, name, lastName, middleName);
        teacherService.addTeacher(newTeacher);
        return "redirect:/teachers";
    }

    @PostMapping("/teachers/update")
    public String updateTeacher(@RequestParam int id,
                                @RequestParam String name,
                                @RequestParam String lastName,
                                @RequestParam String middleName) {
        TeacherModel updatedTeacher = new TeacherModel(id, name, lastName, middleName);
        teacherService.updateTeacher(updatedTeacher);
        return "redirect:/teachers";
    }

    @PostMapping("/teachers/delete")
    public String deleteTeacher(@RequestParam int id) {
        teacherService.deleteTeacher(id);
        return "redirect:/teachers";
    }

    @PostMapping("/teachers/delete/bulk")
    public String deleteTeachersBulk(@RequestParam(value = "ids", required = false) List<Integer> ids) {
        if (ids != null && !ids.isEmpty()) {
            teacherService.deleteTeachersBulk(ids);
        }
        return "redirect:/teachers";
    }

    @GetMapping("/teachers/search")
    public String searchTeachers(@RequestParam("q") String query, Model model,
                                 @RequestParam(name = "page", defaultValue = "1") int page,
                                 @RequestParam(name = "size", defaultValue = "10") int size) {
        if (size < 10) size = 10;
        var all = teacherService.search(query);
        int totalItems = all.size();
        int totalPages = (int) Math.ceil((double) Math.max(totalItems, 1) / size);
        if (page < 1) page = 1;
        if (page > totalPages) page = totalPages;
        int fromIndex = Math.min((page - 1) * size, Math.max(totalItems - 1, 0));
        int toIndex = Math.min(fromIndex + size, totalItems);
        var pageItems = totalItems == 0 ? java.util.List.<com.mpt.journal.model.TeacherModel>of() : all.subList(fromIndex, toIndex);

        model.addAttribute("teachers", pageItems);
        model.addAttribute("page", page);
        model.addAttribute("size", size);
        model.addAttribute("totalPages", totalPages);
        model.addAttribute("totalItems", totalItems);
        return "teacherList";
    }

    @GetMapping("/teachers/filter")
    public String filterTeachers(@RequestParam(required = false) String name,
                                 @RequestParam(required = false) String lastName,
                                 @RequestParam(required = false) String middleName,
                                 Model model,
                                 @RequestParam(name = "page", defaultValue = "1") int page,
                                 @RequestParam(name = "size", defaultValue = "10") int size) {
        if (size < 10) size = 10;
        var all = teacherService.filter(name, lastName, middleName);
        int totalItems = all.size();
        int totalPages = (int) Math.ceil((double) Math.max(totalItems, 1) / size);
        if (page < 1) page = 1;
        if (page > totalPages) page = totalPages;
        int fromIndex = Math.min((page - 1) * size, Math.max(totalItems - 1, 0));
        int toIndex = Math.min(fromIndex + size, totalItems);
        var pageItems = totalItems == 0 ? java.util.List.<com.mpt.journal.model.TeacherModel>of() : all.subList(fromIndex, toIndex);

        model.addAttribute("teachers", pageItems);
        model.addAttribute("page", page);
        model.addAttribute("size", size);
        model.addAttribute("totalPages", totalPages);
        model.addAttribute("totalItems", totalItems);
        return "teacherList";
    }
}


