package ucrs;

import java.util.*;

class Student {
    private final String id;
    private final String password;
    private int registeredCreditHours;
    private final Set<String> completedCourses = new HashSet<>();
    private final List<String> registeredCourses = new ArrayList<>();
    private final List<String> waitlistedCourses = new ArrayList<>();

    public Student(String id, String password, int registeredCreditHours, List<String> completed) {
        this.id = id;
        this.password = password;
        this.registeredCreditHours = registeredCreditHours;
        if (completed != null) {
            this.completedCourses.addAll(completed);
        }
    }

    public String getId() { return id; }
    public String getPassword() { return password; }
    public int getRegisteredCreditHours() { return registeredCreditHours; }
    public void setRegisteredCreditHours(int hours) { this.registeredCreditHours = hours; }
    public Set<String> getCompletedCourses() { return completedCourses; }
    public List<String> getRegisteredCourses() { return registeredCourses; }
    public List<String> getWaitlistedCourses() { return waitlistedCourses; }
}

class Course {
    private final String code;
    private final int credits;
    private final String prerequisite;
    private int availableSeats;

    public Course(String code, int credits, String prerequisite, int availableSeats) {
        this.code = code;
        this.credits = credits;
        this.prerequisite = prerequisite;
        this.availableSeats = availableSeats;
    }

    public String getCode() { return code; }
    public int getCredits() { return credits; }
    public String getPrerequisite() { return prerequisite; }
    public int getAvailableSeats() { return availableSeats; }
    public void setAvailableSeats(int seats) { this.availableSeats = seats; }
}

class DataRepository {
    private final Map<String, Student> students = new HashMap<>();
    private final Map<String, Course> courses = new HashMap<>();

    public DataRepository() {
        resetBaselineData();
    }

    public void resetBaselineData() {
        students.clear();
        courses.clear();

        students.put("S1001", new Student("S1001", "Test@123", 15, List.of("CS101")));
        students.put("S1002", new Student("S1002", "Student@22", 18, List.of("CS101")));
        students.put("S1003", new Student("S1003", "Welcome@3", 12, List.of()));
        students.put("S1004", new Student("S1004", "Test@456", 14, List.of()));
        students.put("S1005", new Student("S1005", "Test@789", 16, List.of()));

        courses.put("SWE301", new Course("SWE301", 3, "CS101", 2));
        courses.put("SWE302", new Course("SWE302", 4, null, 3));
        courses.put("SWE303", new Course("SWE303", 3, null, 10));
        courses.put("SWE401", new Course("SWE401", 3, "SWE301", 2));
        courses.put("SWE499", new Course("SWE499", 3, null, 0));
    }

    public Student findStudent(String id) {
        return students.get(id);
    }

    public Course findCourse(String code) {
        return courses.get(code);
    }
}

class AuthService {
    private final DataRepository repository;

    public AuthService(DataRepository repository) {
        this.repository = repository;
    }

    public boolean login(String studentId, String password) {
        Student student = repository.findStudent(studentId);
        return student != null && student.getPassword().equals(password);
    }
}

class RegistrationService {
    private static final int MAX_CREDITS = 18;
    private final DataRepository repository;

    public RegistrationService(DataRepository repository) {
        this.repository = repository;
    }

    public boolean register(Student student, String courseCode) {
        Course course = repository.findCourse(courseCode);
        if (student == null || course == null) {
            return false;
        }
        if (student.getRegisteredCourses().contains(courseCode)) {
            return false;
        }
        if (course.getAvailableSeats() <= 0) {
            return false;
        }
        if (course.getPrerequisite() != null && !student.getCompletedCourses().contains(course.getPrerequisite())) {
            return false;
        }
        if (student.getRegisteredCreditHours() + course.getCredits() > MAX_CREDITS) {
            return false;
        }

        student.getRegisteredCourses().add(courseCode);
        student.setRegisteredCreditHours(student.getRegisteredCreditHours() + course.getCredits());
        course.setAvailableSeats(course.getAvailableSeats() - 1);
        return true;
    }

    public boolean drop(Student student, String courseCode) {
        Course course = repository.findCourse(courseCode);
        if (student == null || course == null || !student.getRegisteredCourses().contains(courseCode)) {
            return false;
        }
        student.getRegisteredCourses().remove(courseCode);
        student.setRegisteredCreditHours(student.getRegisteredCreditHours() - course.getCredits());
        course.setAvailableSeats(course.getAvailableSeats() + 1);
        return true;
    }
}

class WaitlistResult {
    private final boolean success;
    private final String message;

    public WaitlistResult(boolean success, String message) {
        this.success = success;
        this.message = message;
    }

    public boolean isSuccess() { return success; }
    public String getMessage() { return message; }
}

class WaitlistService {
    private final DataRepository repository;

    public WaitlistService(DataRepository repository) {
        this.repository = repository;
    }

    public WaitlistResult join(Student student, String courseCode) {
        Course course = repository.findCourse(courseCode);
        if (student == null || course == null) {
            return new WaitlistResult(false, "Invalid student or course");
        }
        if (course.getAvailableSeats() > 0) {
            return new WaitlistResult(false, "Course is not full");
        }
        if (student.getWaitlistedCourses().contains(courseCode)) {
            return new WaitlistResult(false, "Already on waitlist");
        }
        student.getWaitlistedCourses().add(courseCode);
        return new WaitlistResult(true, "Added to waitlist");
    }
}
