package com.mpt.journal.service;

import com.mpt.journal.model.TeacherModel;

import java.util.List;

public interface TeacherService {
    List<TeacherModel> findAllTeachers();
    TeacherModel findTeacherById(int id);
    TeacherModel addTeacher(TeacherModel teacher);
    TeacherModel updateTeacher(TeacherModel teacher);
    void deleteTeacher(int id);
    void deleteTeachersBulk(List<Integer> ids);
    List<TeacherModel> search(String query);
    List<TeacherModel> filter(String name, String lastName, String middleName);
}
