package com.mpt.journal.controller;

import com.mpt.journal.model.StudentModel;
import com.mpt.journal.service.StudentService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;

import java.util.Optional;
import java.util.Arrays;
import java.util.List;


//Основная бизнес-логика нашего проекта
@Controller
public class StudentController {

    @Autowired
    private StudentService studentService;

    @GetMapping("/students")
    public String getAllStudents(Model model,
                                 @RequestParam(name = "page", defaultValue = "1") int page,
                                 @RequestParam(name = "size", defaultValue = "10") int size) {
        if (size < 10) size = 10;
        var all = studentService.findAllStudent();
        int totalItems = all.size();
        int totalPages = (int) Math.ceil((double) Math.max(totalItems, 1) / size);
        if (page < 1) page = 1;
        if (page > totalPages) page = totalPages;
        int fromIndex = Math.min((page - 1) * size, Math.max(totalItems - 1, 0));
        int toIndex = Math.min(fromIndex + size, totalItems);
        var pageItems = totalItems == 0 ? java.util.List.<com.mpt.journal.model.StudentModel>of() : all.subList(fromIndex, toIndex);

        model.addAttribute("students", pageItems);
        model.addAttribute("page", page);
        model.addAttribute("size", size);
        model.addAttribute("totalPages", totalPages);
        model.addAttribute("totalItems", totalItems);
        return "studentList";
    }

    @PostMapping("/students/add")
    public String addStudent(@RequestParam String name,
                             @RequestParam String lastName,
                             @RequestParam String firstName,
                             @RequestParam String middleName) {
        StudentModel newStudent = new StudentModel(0, name, lastName, firstName, middleName); // тут мы получаем данные с главных полей, id задается автоматически из нашего репозитория
        studentService.addStudent(newStudent); // добавление студента в оперативную память(после перезапуска проекта, все данные стираются)
        return "redirect:/students"; // Здесь мы с вами используем redirect на наш GetMapping, чтобы не создавать много однотипных страниц, считай просто презагружаем страницу с новыми данными
    }

    @PostMapping("/students/update")
    public String updateStudent(@RequestParam int id,
                                @RequestParam String name,
                                @RequestParam String lastName,
                                @RequestParam String firstName,
                                @RequestParam String middleName) {
        StudentModel updatedStudent = new StudentModel(id, name, lastName, firstName, middleName); // Получаем новые данные из полей для обновления
        studentService.updateStudent(updatedStudent); // Ссылаемся на наш сервис для обновления по id
        return "redirect:/students"; // Здесь мы с вами используем redirect на наш GetMapping, чтобы не создавать много однотипных страниц, считай просто презагружаем страницу с новыми данными
    }

    @PostMapping("/students/delete")
    public String deleteStudent(@RequestParam int id) {
        studentService.deleteStudent(id); // Ссылаемся на наш сервис для удаления по id
        return "redirect:/students"; // Здесь мы с вами используем redirect на наш GetMapping, чтобы не создавать много однотипных страниц, считай просто презагружаем страницу с новыми данными
    }

    @PostMapping("/students/delete/bulk")
    public String deleteStudentsBulk(@RequestParam(value = "ids", required = false) List<Integer> ids) {
        if (ids != null && !ids.isEmpty()) {
            studentService.deleteStudentsBulk(ids);
        }
        return "redirect:/students";
    }

    @GetMapping("/students/search")
    public String searchStudents(@RequestParam("q") String query, Model model,
                                 @RequestParam(name = "page", defaultValue = "1") int page,
                                 @RequestParam(name = "size", defaultValue = "10") int size) {
        if (size < 10) size = 10;
        var all = studentService.search(query);
        int totalItems = all.size();
        int totalPages = (int) Math.ceil((double) Math.max(totalItems, 1) / size);
        if (page < 1) page = 1;
        if (page > totalPages) page = totalPages;
        int fromIndex = Math.min((page - 1) * size, Math.max(totalItems - 1, 0));
        int toIndex = Math.min(fromIndex + size, totalItems);
        var pageItems = totalItems == 0 ? java.util.List.<com.mpt.journal.model.StudentModel>of() : all.subList(fromIndex, toIndex);

        model.addAttribute("students", pageItems);
        model.addAttribute("page", page);
        model.addAttribute("size", size);
        model.addAttribute("totalPages", totalPages);
        model.addAttribute("totalItems", totalItems);
        return "studentList";
    }

    @GetMapping("/students/filter")
    public String filterStudents(@RequestParam(required = false) String name,
                                 @RequestParam(required = false) String lastName,
                                 @RequestParam(required = false) String firstName,
                                 Model model,
                                 @RequestParam(name = "page", defaultValue = "1") int page,
                                 @RequestParam(name = "size", defaultValue = "10") int size) {
        if (size < 10) size = 10;
        var all = studentService.filter(name, lastName, firstName);
        int totalItems = all.size();
        int totalPages = (int) Math.ceil((double) Math.max(totalItems, 1) / size);
        if (page < 1) page = 1;
        if (page > totalPages) page = totalPages;
        int fromIndex = Math.min((page - 1) * size, Math.max(totalItems - 1, 0));
        int toIndex = Math.min(fromIndex + size, totalItems);
        var pageItems = totalItems == 0 ? java.util.List.<com.mpt.journal.model.StudentModel>of() : all.subList(fromIndex, toIndex);

        model.addAttribute("students", pageItems);
        model.addAttribute("page", page);
        model.addAttribute("size", size);
        model.addAttribute("totalPages", totalPages);
        model.addAttribute("totalItems", totalItems);
        return "studentList";
    }
}
