package com.qiuguanru.coursenotes.model;

public class CourseUpdateRequest {
    public String name;
    public String semester;
    public String classTime;

    public CourseUpdateRequest(String name, String semester, String classTime) {
        this.name = name;
        this.semester = semester;
        this.classTime = classTime;
    }
}

