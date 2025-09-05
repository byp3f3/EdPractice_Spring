package com.mpt.journal.model;

public class TeacherModel {
    private int Id;
    private String Name;
    private String LastName;
    private String MiddleName;

    public TeacherModel(int id, String name, String lastName, String middleName) {
        Id = id;
        Name = name;
        LastName = lastName;
        MiddleName = middleName;
    }

    public int getId() {
        return Id;
    }

    public String getLastName() {
        return LastName;
    }

    public String getName() {
        return Name;
    }

    public String getMiddleName() {
        return MiddleName;
    }

    public void setId(int id) {
        Id = id;
    }

    public void setLastName(String lastName) {
        LastName = lastName;
    }

    public void setName(String name) {
        Name = name;
    }

    public void setMiddleName(String middleName) {
        MiddleName = middleName;
    }
}
