package com.mpt.journal.repository;

import com.mpt.journal.model.StudentModel;
import org.springframework.stereotype.Repository;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.stream.IntStream;

@Repository

//Репозиторий отвечает за хранение и управление данными студентов в памяти. Он предоставляет методы для выполнения операций(обычные CRUD действия с данными)
public class InMemoryStudentRepository {
    private List<StudentModel> students = new ArrayList<>();
    private AtomicInteger idCounter = new AtomicInteger(1); // Генерация уникального ID

    public StudentModel addStudent(StudentModel student) {
        student.setId(idCounter.getAndIncrement()); // Установка уникального ID
        students.add(student);
        return student;
    }

    public StudentModel updateStudent(StudentModel student) {
        for (int i = 0; i < students.size(); i++) {
            if (students.get(i).getId() == student.getId()) {
                students.set(i, student);
                return student;
            }
        }
        return null; // Студент не найден
    }

    public void deleteStudent(int id) {
        students.removeIf(student -> student.getId() == id);
    }

    public void deleteStudentsBulk(List<Integer> ids) {
        students.removeIf(s -> ids.contains(s.getId()));
    }

    public List<StudentModel> findAllStudents() {
        return new ArrayList<>(students);
    }

    public StudentModel findStudentById(int id) {
        return students.stream()
                .filter(student -> student.getId() == id)
                .findFirst()
                .orElse(null);
    }

    // Поиск по параметрам, кроме id
    public List<StudentModel> search(String query) {
        String q = query == null ? "" : query.toLowerCase();
        List<StudentModel> result = new ArrayList<>();
        for (StudentModel s : students) {
            if ((s.getName() != null && s.getName().toLowerCase().contains(q)) ||
                (s.getLastName() != null && s.getLastName().toLowerCase().contains(q)) ||
                (s.getFirstName() != null && s.getFirstName().toLowerCase().contains(q)) ||
                (s.getMiddleName() != null && s.getMiddleName().toLowerCase().contains(q))) {
                result.add(s);
            }
        }
        return result;
    }

    // Фильтрация по 3 критериям: name, lastName, firstName
    public List<StudentModel> filter(String name, String lastName, String firstName) {
        String n = name == null ? null : name.toLowerCase();
        String ln = lastName == null ? null : lastName.toLowerCase();
        String fn = firstName == null ? null : firstName.toLowerCase();
        List<StudentModel> result = new ArrayList<>();
        for (StudentModel s : students) {
            boolean match = true;
            if (n != null && !n.isEmpty()) match &= s.getName() != null && s.getName().toLowerCase().contains(n);
            if (ln != null && !ln.isEmpty()) match &= s.getLastName() != null && s.getLastName().toLowerCase().contains(ln);
            if (fn != null && !fn.isEmpty()) match &= s.getFirstName() != null && s.getFirstName().toLowerCase().contains(fn);
            if (match) result.add(s);
        }
        return result;
    }
}
