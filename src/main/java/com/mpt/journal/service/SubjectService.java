package com.mpt.journal.service;

import com.mpt.journal.model.SubjectModel;

import java.util.List;

public interface SubjectService {
    List<SubjectModel> findAllSubjects();
    SubjectModel findSubjectById(int id);
    SubjectModel addSubject(SubjectModel subject);
    SubjectModel updateSubject(SubjectModel subject);
    void deleteSubject(int id);
    void deleteSubjectsBulk(List<Integer> ids);
    List<SubjectModel> search(String query);
    List<SubjectModel> filter(String title, String description, String contains);
}


