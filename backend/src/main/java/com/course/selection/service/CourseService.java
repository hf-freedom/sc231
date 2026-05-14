package com.course.selection.service;

import com.course.selection.model.*;
import org.springframework.stereotype.Service;

import java.util.*;
import java.util.concurrent.ConcurrentHashMap;
import java.util.stream.Collectors;

@Service
public class CourseService {
    private final Map<String, Course> courses = new ConcurrentHashMap<>();
    private final Map<String, Student> students = new ConcurrentHashMap<>();
    private final List<SelectionRecord> records = new ArrayList<>();

    public CourseService() {
        initSampleData();
    }

    private void initSampleData() {
        Student s1 = new Student();
        s1.setId("S001");
        s1.setName("张三");
        s1.setMajor("计算机科学");
        s1.setGrade(2022);
        students.put(s1.getId(), s1);

        Student s2 = new Student();
        s2.setId("S002");
        s2.setName("李四");
        s2.setMajor("软件工程");
        s2.setGrade(2022);
        students.put(s2.getId(), s2);

        Student s3 = new Student();
        s3.setId("S003");
        s3.setName("王五");
        s3.setMajor("计算机科学");
        s3.setGrade(2023);
        students.put(s3.getId(), s3);

        Course c1 = new Course();
        c1.setId("C001");
        c1.setName("数据结构");
        c1.setTeacher("张教授");
        c1.setClassroom("A101");
        c1.setCapacity(30);
        c1.setCredits(3);
        c1.setDayOfWeek("周一");
        c1.setStartPeriod(1);
        c1.setEndPeriod(2);
        courses.put(c1.getId(), c1);

        Course c2 = new Course();
        c2.setId("C002");
        c2.setName("操作系统");
        c2.setTeacher("李教授");
        c2.setClassroom("A102");
        c2.setCapacity(25);
        c2.setCredits(3);
        c2.setDayOfWeek("周二");
        c2.setStartPeriod(3);
        c2.setEndPeriod(4);
        courses.put(c2.getId(), c2);

        Course c3 = new Course();
        c3.setId("C003");
        c3.setName("计算机网络");
        c3.setTeacher("张教授");
        c3.setClassroom("B201");
        c3.setCapacity(20);
        c3.setCredits(2);
        c3.setDayOfWeek("周三");
        c3.setStartPeriod(5);
        c3.setEndPeriod(6);
        courses.put(c3.getId(), c3);
    }

    public List<Course> getAllCourses() {
        return new ArrayList<>(courses.values());
    }

    public Course getCourseById(String id) {
        return courses.get(id);
    }

    public Course createCourse(Course course) {
        if (hasTeacherConflict(course)) {
            throw new RuntimeException("该教师在同一时间段已有课程安排");
        }
        course.setId("C" + String.format("%03d", courses.size() + 1));
        courses.put(course.getId(), course);
        return course;
    }

    private boolean hasTeacherConflict(Course newCourse) {
        for (Course existing : courses.values()) {
            if (existing.getId().equals(newCourse.getId())) continue;
            if (existing.getTeacher().equals(newCourse.getTeacher()) &&
                existing.getDayOfWeek().equals(newCourse.getDayOfWeek()) &&
                timeOverlap(existing, newCourse)) {
                return true;
            }
        }
        return false;
    }

    private boolean timeOverlap(Course c1, Course c2) {
        return !(c1.getEndPeriod() < c2.getStartPeriod() || c2.getEndPeriod() < c1.getStartPeriod());
    }

    public Course lockCourse(String courseId) {
        Course course = courses.get(courseId);
        if (course != null) {
            course.setLocked(true);
        }
        return course;
    }

    public Course unlockCourse(String courseId) {
        Course course = courses.get(courseId);
        if (course != null) {
            course.setLocked(false);
        }
        return course;
    }

    public List<Student> getAllStudents() {
        return new ArrayList<>(students.values());
    }

    public Student getStudentById(String id) {
        return students.get(id);
    }

    public Student createStudent(Student student) {
        student.setId("S" + String.format("%03d", students.size() + 1));
        students.put(student.getId(), student);
        return student;
    }

    public synchronized Map<String, Object> selectCourse(String studentId, String courseId) {
        Student student = students.get(studentId);
        Course course = courses.get(courseId);
        Map<String, Object> result = new HashMap<>();

        if (student == null || course == null) {
            result.put("success", false);
            result.put("message", "学生或课程不存在");
            return result;
        }

        if (course.isLocked()) {
            result.put("success", false);
            result.put("message", "课程已锁定，无法选课");
            return result;
        }

        if (student.getEnrolledCourses().contains(courseId)) {
            result.put("success", false);
            result.put("message", "已选修该课程");
            return result;
        }

        int currentCredits = calculateTotalCredits(student);
        if (currentCredits + course.getCredits() > student.getMaxCredits()) {
            result.put("success", false);
            result.put("message", "学分超出上限，当前学分: " + currentCredits + ", 上限: " + student.getMaxCredits());
            return result;
        }

        if (hasTimeConflict(student, course)) {
            result.put("success", false);
            result.put("message", "上课时间冲突");
            return result;
        }

        if (course.isFull()) {
            if (!course.getWaitingList().contains(studentId)) {
                course.getWaitingList().offer(studentId);
                student.getWaitingCourses().add(courseId);
                sortWaitingListByPriority(course);
                addRecord(studentId, courseId, "WAITING");
            }
            int position = new ArrayList<>(course.getWaitingList()).indexOf(studentId) + 1;
            result.put("success", true);
            result.put("message", "课程已满，已加入候补队列，当前排名: " + position);
            result.put("isWaiting", true);
            result.put("waitingPosition", position);
            return result;
        }

        course.getEnrolledStudents().add(studentId);
        student.getEnrolledCourses().add(courseId);
        student.getWaitingCourses().remove(courseId);
        addRecord(studentId, courseId, "ENROLLED");

        result.put("success", true);
        result.put("message", "选课成功");
        result.put("isWaiting", false);
        return result;
    }

    private int calculateTotalCredits(Student student) {
        return student.getEnrolledCourses().stream()
                .map(courseId -> courses.get(courseId))
                .filter(Objects::nonNull)
                .mapToInt(Course::getCredits)
                .sum();
    }

    private boolean hasTimeConflict(Student student, Course newCourse) {
        for (String enrolledId : student.getEnrolledCourses()) {
            Course enrolled = courses.get(enrolledId);
            if (enrolled != null &&
                enrolled.getDayOfWeek().equals(newCourse.getDayOfWeek()) &&
                timeOverlap(enrolled, newCourse)) {
                return true;
            }
        }
        return false;
    }

    private void sortWaitingListByPriority(Course course) {
        List<String> waitingList = new ArrayList<>(course.getWaitingList());
        waitingList.sort((s1Id, s2Id) -> {
            Student s1 = students.get(s1Id);
            Student s2 = students.get(s2Id);
            if (s1 == null || s2 == null) return 0;

            List<Integer> gradePriority = course.getGradePriority();
            List<String> majorPriority = course.getMajorPriority();

            int g1 = gradePriority != null && gradePriority.contains(s1.getGrade()) 
                ? gradePriority.indexOf(s1.getGrade()) : gradePriority != null ? gradePriority.size() : 999;
            int g2 = gradePriority != null && gradePriority.contains(s2.getGrade()) 
                ? gradePriority.indexOf(s2.getGrade()) : gradePriority != null ? gradePriority.size() : 999;

            int m1 = majorPriority != null && majorPriority.contains(s1.getMajor()) 
                ? majorPriority.indexOf(s1.getMajor()) : majorPriority != null ? majorPriority.size() : 999;
            int m2 = majorPriority != null && majorPriority.contains(s2.getMajor()) 
                ? majorPriority.indexOf(s2.getMajor()) : majorPriority != null ? majorPriority.size() : 999;

            int score1 = g1 + m1;
            int score2 = g2 + m2;

            if (score1 != score2) {
                return Integer.compare(score1, score2);
            }
            return s1Id.compareTo(s2Id);
        });

        course.getWaitingList().clear();
        course.getWaitingList().addAll(waitingList);
    }

    public synchronized Map<String, Object> dropCourse(String studentId, String courseId) {
        Student student = students.get(studentId);
        Course course = courses.get(courseId);
        Map<String, Object> result = new HashMap<>();
        List<Map<String, String>> supplementResults = new ArrayList<>();

        if (student == null || course == null) {
            result.put("success", false);
            result.put("message", "学生或课程不存在");
            return result;
        }

        if (course.isLocked()) {
            result.put("success", false);
            result.put("message", "课程已锁定，无法退课");
            return result;
        }

        if (!student.getEnrolledCourses().contains(courseId)) {
            result.put("success", false);
            result.put("message", "未选修该课程");
            return result;
        }

        course.getEnrolledStudents().remove(studentId);
        student.getEnrolledCourses().remove(courseId);
        course.setDropCount(course.getDropCount() + 1);
        addRecord(studentId, courseId, "DROPPED");

        while (!course.isFull() && !course.getWaitingList().isEmpty()) {
            String nextStudentId = course.getWaitingList().poll();
            Student nextStudent = students.get(nextStudentId);
            Map<String, String> supplementInfo = new HashMap<>();
            if (nextStudent != null) {
                nextStudent.getWaitingCourses().remove(courseId);
                supplementInfo.put("studentId", nextStudentId);
                supplementInfo.put("studentName", nextStudent.getName());
                if (hasTimeConflict(nextStudent, course)) {
                    supplementInfo.put("status", "SKIPPED");
                    supplementInfo.put("reason", "时间冲突");
                    supplementResults.add(supplementInfo);
                } else if (calculateTotalCredits(nextStudent) + course.getCredits() > nextStudent.getMaxCredits()) {
                    supplementInfo.put("status", "SKIPPED");
                    supplementInfo.put("reason", "学分超出上限");
                    supplementResults.add(supplementInfo);
                } else {
                    course.getEnrolledStudents().add(nextStudentId);
                    nextStudent.getEnrolledCourses().add(courseId);
                    addRecord(nextStudentId, courseId, "ENROLLED");
                    supplementInfo.put("status", "SUCCESS");
                    supplementInfo.put("reason", "补位成功");
                    supplementResults.add(supplementInfo);
                    break;
                }
            }
        }

        result.put("success", true);
        result.put("message", "退课成功");
        result.put("supplementResults", supplementResults);
        return result;
    }

    public Map<String, Object> removeFromWaitingList(String studentId, String courseId) {
        Student student = students.get(studentId);
        Course course = courses.get(courseId);
        Map<String, Object> result = new HashMap<>();

        if (student == null || course == null) {
            result.put("success", false);
            result.put("message", "学生或课程不存在");
            return result;
        }

        if (course.isLocked()) {
            result.put("success", false);
            result.put("message", "课程已锁定");
            return result;
        }

        List<String> waitingList = new ArrayList<>(course.getWaitingList());
        waitingList.remove(studentId);
        course.getWaitingList().clear();
        course.getWaitingList().addAll(waitingList);
        student.getWaitingCourses().remove(courseId);

        result.put("success", true);
        result.put("message", "已取消候补");
        return result;
    }

    private void addRecord(String studentId, String courseId, String status) {
        SelectionRecord record = new SelectionRecord();
        record.setId("R" + System.currentTimeMillis());
        record.setStudentId(studentId);
        record.setCourseId(courseId);
        record.setStatus(status);
        records.add(record);
    }

    public List<CourseStatistics> getStatistics() {
        List<CourseStatistics> statsList = new ArrayList<>();
        for (Course course : courses.values()) {
            CourseStatistics stats = new CourseStatistics();
            stats.setCourseId(course.getId());
            stats.setCourseName(course.getName());
            stats.setEnrolledCount(course.getEnrolledCount());
            stats.setWaitingCount(course.getWaitingCount());
            stats.setDropCount(course.getDropCount());

            Map<Integer, Integer> gradeDist = new HashMap<>();
            Map<String, Integer> majorDist = new HashMap<>();

            for (String studentId : course.getEnrolledStudents()) {
                Student student = students.get(studentId);
                if (student != null) {
                    gradeDist.put(student.getGrade(), gradeDist.getOrDefault(student.getGrade(), 0) + 1);
                    majorDist.put(student.getMajor(), majorDist.getOrDefault(student.getMajor(), 0) + 1);
                }
            }

            stats.setGradeDistribution(gradeDist);
            stats.setMajorDistribution(majorDist);
            statsList.add(stats);
        }
        return statsList;
    }

    public List<SelectionRecord> getRecords() {
        return new ArrayList<>(records);
    }
}
