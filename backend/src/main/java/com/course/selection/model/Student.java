package com.course.selection.model;

import java.util.ArrayList;
import java.util.List;

public class Student {
    private String id;
    private String name;
    private String major;
    private int grade;
    private int maxCredits;
    private List<String> enrolledCourses;
    private List<String> waitingCourses;

    public Student() {
        this.enrolledCourses = new ArrayList<>();
        this.waitingCourses = new ArrayList<>();
        this.maxCredits = 25;
    }

    public int getCurrentCredits() {
        return enrolledCourses.size();
    }

    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getMajor() {
        return major;
    }

    public void setMajor(String major) {
        this.major = major;
    }

    public int getGrade() {
        return grade;
    }

    public void setGrade(int grade) {
        this.grade = grade;
    }

    public int getMaxCredits() {
        return maxCredits;
    }

    public void setMaxCredits(int maxCredits) {
        this.maxCredits = maxCredits;
    }

    public List<String> getEnrolledCourses() {
        return enrolledCourses;
    }

    public void setEnrolledCourses(List<String> enrolledCourses) {
        this.enrolledCourses = enrolledCourses;
    }

    public List<String> getWaitingCourses() {
        return waitingCourses;
    }

    public void setWaitingCourses(List<String> waitingCourses) {
        this.waitingCourses = waitingCourses;
    }
}
