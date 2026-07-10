package com.db.automation.models;

import java.sql.Timestamp;

public class User {

    private int id;
    private String name;
    private String email;
    private int age;
    private String grade;
    private Timestamp createdAt;

    public User() {}

    public User(String name, String email, int age, String grade) {
        this.name  = name;
        this.email = email;
        this.age   = age;
        this.grade = grade;
    }

    public int getId()                    { return id; }
    public void setId(int id)             { this.id = id; }

    public String getName()               { return name; }
    public void setName(String name)      { this.name = name; }

    public String getEmail()              { return email; }
    public void setEmail(String email)    { this.email = email; }

    public int getAge()                   { return age; }
    public void setAge(int age)           { this.age = age; }

    public String getGrade()              { return grade; }
    public void setGrade(String grade)    { this.grade = grade; }

    public Timestamp getCreatedAt()       { return createdAt; }
    public void setCreatedAt(Timestamp t) { this.createdAt = t; }

    @Override
    public String toString() {
        return "User{id=" + id
                + ", name='" + name
                + "', email='" + email
                + "', age=" + age
                + ", grade='" + grade + "'}";
    }
}