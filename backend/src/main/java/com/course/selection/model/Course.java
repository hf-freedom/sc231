package com.course.selection.model;

import java.util.ArrayList;
import java.util.LinkedList;
import java.util.List;
import java.util.Queue;

public class Course {
    private String id;
    private String name;
    private String teacher;
    private String classroom;
    private int capacity;
    private int credits;
    private String dayOfWeek;
    private int startPeriod;
    private int endPeriod;
    private boolean locked;
    private List<String> enrolledStudents;
    private Queue<String> waitingList;
    private int dropCount;
    private List<Integer> gradePriority;
    private List<String> majorPriority;

    public Course() {
        this.enrolledStudents = new ArrayList<>();
        this.waitingList = new LinkedList<>();
        this.dropCount = 0;
        this.locked = false;
        this.gradePriority = new ArrayList<>();
        this.majorPriority = new ArrayList<>();
    }

    public int getEnrolledCount() {
        return enrolledStudents.size();
    }

    public int getWaitingCount() {
        return waitingList.size();
    }

    public boolean isFull() {
        return enrolledStudents.size() >= capacity;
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

    public String getTeacher() {
        return teacher;
    }

    public void setTeacher(String teacher) {
        this.teacher = teacher;
    }

    public String getClassroom() {
        return classroom;
    }

    public void setClassroom(String classroom) {
        this.classroom = classroom;
    }

    public int getCapacity() {
        return capacity;
    }

    public void setCapacity(int capacity) {
        this.capacity = capacity;
    }

    public int getCredits() {
        return credits;
    }

    public void setCredits(int credits) {
        this.credits = credits;
    }

    public String getDayOfWeek() {
        return dayOfWeek;
    }

    public void setDayOfWeek(String dayOfWeek) {
        this.dayOfWeek = dayOfWeek;
    }

    public int getStartPeriod() {
        return startPeriod;
    }

    public void setStartPeriod(int startPeriod) {
        this.startPeriod = startPeriod;
    }

    public int getEndPeriod() {
        return endPeriod;
    }

    public void setEndPeriod(int endPeriod) {
        this.endPeriod = endPeriod;
    }

    public boolean isLocked() {
        return locked;
    }

    public void setLocked(boolean locked) {
        this.locked = locked;
    }

    public List<String> getEnrolledStudents() {
        return enrolledStudents;
    }

    public void setEnrolledStudents(List<String> enrolledStudents) {
        this.enrolledStudents = enrolledStudents;
    }

    public Queue<String> getWaitingList() {
        return waitingList;
    }

    public void setWaitingList(Queue<String> waitingList) {
        this.waitingList = waitingList;
    }

    public int getDropCount() {
        return dropCount;
    }

    public void setDropCount(int dropCount) {
        this.dropCount = dropCount;
    }

    public List<Integer> getGradePriority() {
        return gradePriority;
    }

    public void setGradePriority(List<Integer> gradePriority) {
        this.gradePriority = gradePriority;
    }

    public List<String> getMajorPriority() {
        return majorPriority;
    }

    public void setMajorPriority(List<String> majorPriority) {
        this.majorPriority = majorPriority;
    }
}
