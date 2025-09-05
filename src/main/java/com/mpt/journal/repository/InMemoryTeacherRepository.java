package com.mpt.journal.repository;

import com.mpt.journal.model.TeacherModel;
import org.springframework.stereotype.Repository;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.atomic.AtomicInteger;

@Repository
public class InMemoryTeacherRepository {
    private List<TeacherModel> teachers = new ArrayList<>();
    private AtomicInteger idCounter = new AtomicInteger(1);

    public TeacherModel addTeacher(TeacherModel teacher) {
        teacher.setId(idCounter.getAndIncrement());
        teachers.add(teacher);
        return teacher;
    }

    public TeacherModel updateTeacher(TeacherModel teacher) {
        for (int i = 0; i < teachers.size(); i++) {
            if (teachers.get(i).getId() == teacher.getId()) {
                teachers.set(i, teacher);
                return teacher;
            }
        }
        return null;
    }

    public void deleteTeacher(int id) {
        teachers.removeIf(t -> t.getId() == id);
    }

    public void deleteTeachersBulk(List<Integer> ids) {
        teachers.removeIf(t -> ids.contains(t.getId()));
    }

    public List<TeacherModel> findAllTeachers() {
        return new ArrayList<>(teachers);
    }

    public TeacherModel findTeacherById(int id) {
        return teachers.stream()
                .filter(t -> t.getId() == id)
                .findFirst()
                .orElse(null);
    }

    public List<TeacherModel> search(String query) {
        String q = query == null ? "" : query.toLowerCase();
        List<TeacherModel> result = new ArrayList<>();
        for (TeacherModel t : teachers) {
            if ((t.getName() != null && t.getName().toLowerCase().contains(q)) ||
                (t.getLastName() != null && t.getLastName().toLowerCase().contains(q)) ||
                (t.getMiddleName() != null && t.getMiddleName().toLowerCase().contains(q))) {
                result.add(t);
            }
        }
        return result;
    }

    public List<TeacherModel> filter(String name, String lastName, String middleName) {
        String n = name == null ? null : name.toLowerCase();
        String ln = lastName == null ? null : lastName.toLowerCase();
        String mn = middleName == null ? null : middleName.toLowerCase();
        List<TeacherModel> result = new ArrayList<>();
        for (TeacherModel t : teachers) {
            boolean match = true;
            if (n != null && !n.isEmpty()) match &= t.getName() != null && t.getName().toLowerCase().contains(n);
            if (ln != null && !ln.isEmpty()) match &= t.getLastName() != null && t.getLastName().toLowerCase().contains(ln);
            if (mn != null && !mn.isEmpty()) match &= t.getMiddleName() != null && t.getMiddleName().toLowerCase().contains(mn);
            if (match) result.add(t);
        }
        return result;
    }
}
