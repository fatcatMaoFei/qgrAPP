package com.qiuguanru.coursenotes.model;

public class CourseCreateRequest {
    public String name;
    public String semester;
    public String classTime;

    public CourseCreateRequest(String name, String semester, String classTime) {
        this.name = name;
        this.semester = semester;
        this.classTime = classTime;
    }
}

