package com.mpt.journal.repository;

import com.mpt.journal.model.SubjectModel;
import org.springframework.stereotype.Repository;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.atomic.AtomicInteger;

@Repository
public class InMemorySubjectRepository {
    private List<SubjectModel> subjects = new ArrayList<>();
    private AtomicInteger idCounter = new AtomicInteger(1);

    public SubjectModel addSubject(SubjectModel subject) {
        subject.setId(idCounter.getAndIncrement());
        subjects.add(subject);
        return subject;
    }

    public SubjectModel updateSubject(SubjectModel subject) {
        for (int i = 0; i < subjects.size(); i++) {
            if (subjects.get(i).getId() == subject.getId()) {
                subjects.set(i, subject);
                return subject;
            }
        }
        return null;
    }

    public void deleteSubject(int id) {
        subjects.removeIf(s -> s.getId() == id);
    }

    public void deleteSubjectsBulk(List<Integer> ids) {
        subjects.removeIf(s -> ids.contains(s.getId()));
    }

    public List<SubjectModel> findAllSubjects() {
        return new ArrayList<>(subjects);
    }

    public SubjectModel findSubjectById(int id) {
        return subjects.stream()
                .filter(s -> s.getId() == id)
                .findFirst()
                .orElse(null);
    }

    public List<SubjectModel> search(String query) {
        String q = query == null ? "" : query.toLowerCase();
        List<SubjectModel> result = new ArrayList<>();
        for (SubjectModel s : subjects) {
            if ((s.getTitle() != null && s.getTitle().toLowerCase().contains(q)) ||
                (s.getDescription() != null && s.getDescription().toLowerCase().contains(q))) {
                result.add(s);
            }
        }
        return result;
    }

    public List<SubjectModel> filter(String title, String description, String contains) {
        String t = title == null ? null : title.toLowerCase();
        String d = description == null ? null : description.toLowerCase();
        String c = contains == null ? null : contains.toLowerCase();
        List<SubjectModel> result = new ArrayList<>();
        for (SubjectModel s : subjects) {
            boolean match = true;
            if (t != null && !t.isEmpty()) match &= s.getTitle() != null && s.getTitle().toLowerCase().contains(t);
            if (d != null && !d.isEmpty()) match &= s.getDescription() != null && s.getDescription().toLowerCase().contains(d);
            if (c != null && !c.isEmpty()) match &= s.getDescription() != null && s.getDescription().toLowerCase().contains(c);
            if (match) result.add(s);
        }
        return result;
    }
}


