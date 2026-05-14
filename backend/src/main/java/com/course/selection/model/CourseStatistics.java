package com.course.selection.model;

import java.util.Map;

public class CourseStatistics {
    private String courseId;
    private String courseName;
    private int enrolledCount;
    private int waitingCount;
    private int dropCount;
    private Map<Integer, Integer> gradeDistribution;
    private Map<String, Integer> majorDistribution;

    public String getCourseId() {
        return courseId;
    }

    public void setCourseId(String courseId) {
        this.courseId = courseId;
    }

    public String getCourseName() {
        return courseName;
    }

    public void setCourseName(String courseName) {
        this.courseName = courseName;
    }

    public int getEnrolledCount() {
        return enrolledCount;
    }

    public void setEnrolledCount(int enrolledCount) {
        this.enrolledCount = enrolledCount;
    }

    public int getWaitingCount() {
        return waitingCount;
    }

    public void setWaitingCount(int waitingCount) {
        this.waitingCount = waitingCount;
    }

    public int getDropCount() {
        return dropCount;
    }

    public void setDropCount(int dropCount) {
        this.dropCount = dropCount;
    }

    public Map<Integer, Integer> getGradeDistribution() {
        return gradeDistribution;
    }

    public void setGradeDistribution(Map<Integer, Integer> gradeDistribution) {
        this.gradeDistribution = gradeDistribution;
    }

    public Map<String, Integer> getMajorDistribution() {
        return majorDistribution;
    }

    public void setMajorDistribution(Map<String, Integer> majorDistribution) {
        this.majorDistribution = majorDistribution;
    }
}
