package com.mpt.journal.service;

import com.mpt.journal.model.SubjectModel;
import com.mpt.journal.repository.InMemorySubjectRepository;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class InMemorySubjectServiceImpl implements SubjectService {

    private final InMemorySubjectRepository subjectRepository;

    public InMemorySubjectServiceImpl(InMemorySubjectRepository subjectRepository) {
        this.subjectRepository = subjectRepository;
    }

    @Override
    public List<SubjectModel> findAllSubjects() {
        return subjectRepository.findAllSubjects();
    }

    @Override
    public SubjectModel findSubjectById(int id) {
        return subjectRepository.findSubjectById(id);
    }

    @Override
    public SubjectModel addSubject(SubjectModel subject) {
        return subjectRepository.addSubject(subject);
    }

    @Override
    public SubjectModel updateSubject(SubjectModel subject) {
        return subjectRepository.updateSubject(subject);
    }

    @Override
    public void deleteSubject(int id) {
        subjectRepository.deleteSubject(id);
    }

    @Override
    public void deleteSubjectsBulk(List<Integer> ids) {
        subjectRepository.deleteSubjectsBulk(ids);
    }

    @Override
    public List<SubjectModel> search(String query) {
        return subjectRepository.search(query);
    }

    @Override
    public List<SubjectModel> filter(String title, String description, String contains) {
        return subjectRepository.filter(title, description, contains);
    }
}


