package ucrs;

import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class WaitlistServiceTest {
    private DataRepository repository;
    private WaitlistService waitlistService;

    @BeforeEach
    void setUp() {
        repository = new DataRepository();
        waitlistService = new WaitlistService(repository);
    }

    @Test
    void studentCanJoinFullCourseWaitlist() {
        Student student = repository.findStudent("S1003");
        Course course = repository.findCourse("SWE499");

        WaitlistResult result = waitlistService.join(student, "SWE499");

        assertTrue(result.isSuccess());
        assertTrue(student.getWaitlistedCourses().contains("SWE499"));
        assertEquals(12, student.getRegisteredCreditHours());
        assertEquals(0, course.getAvailableSeats());
    }

    @Test
    void duplicateWaitlistIsRejected() {
        Student student = repository.findStudent("S1003");
        Course course = repository.findCourse("SWE499");

        WaitlistResult firstAttempt = waitlistService.join(student, "SWE499");
        WaitlistResult secondAttempt = waitlistService.join(student, "SWE499");

        assertTrue(firstAttempt.isSuccess());
        assertFalse(secondAttempt.isSuccess());
        assertEquals(0, course.getAvailableSeats());
        assertEquals(12, student.getRegisteredCreditHours());
        long occurrences = student.getWaitlistedCourses().stream()
                .filter(c -> c.equals("SWE499"))
                .count();
        assertEquals(1, occurrences);
    }
}
