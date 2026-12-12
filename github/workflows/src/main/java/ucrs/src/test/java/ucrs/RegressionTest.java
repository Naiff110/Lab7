package ucrs;

import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class RegressionTest {
    private DataRepository repository;
    private AuthService authService;
    private RegistrationService registrationService;

    @BeforeEach
    void setUp() {
        repository = new DataRepository();
        authService = new AuthService(repository);
        registrationService = new RegistrationService(repository);
    }

    @Test
    void reg01_validLogin() {
        assertTrue(authService.login("S1001", "Test@123"));
    }

    @Test
    void reg02_invalidPassword() {
        assertFalse(authService.login("S1001", "WrongPass@123"));
    }

    @Test
    void reg03_exactly18CreditsAccepted() {
        Student s1004 = repository.findStudent("S1004");
        assertTrue(registrationService.register(s1004, "SWE302"));
        assertEquals(18, s1004.getRegisteredCreditHours());
    }

    @Test
    void reg04_moreThan18CreditsRejected() {
        Student s1005 = repository.findStudent("S1005");
        assertFalse(registrationService.register(s1005, "SWE302"));
        assertEquals(16, s1005.getRegisteredCreditHours());
    }

    @Test
    void reg05_missingPrerequisiteRejected() {
        Student s1003 = repository.findStudent("S1003");
        assertFalse(registrationService.register(s1003, "SWE301"));
    }

    @Test
    void reg06_duplicateRegistrationRejected() {
        Student s1003 = repository.findStudent("S1003");
        assertTrue(registrationService.register(s1003, "SWE303"));
        assertFalse(registrationService.register(s1003, "SWE303"));
    }

    @Test
    void reg07_successfulRegistrationUpdatesStudentAndCourse() {
        Student s1003 = repository.findStudent("S1003");
        Course swe303 = repository.findCourse("SWE303");
        int beforeCredits = s1003.getRegisteredCreditHours();
        int beforeSeats = swe303.getAvailableSeats();

        assertTrue(registrationService.register(s1003, "SWE303"));
        assertEquals(beforeCredits + swe303.getCredits(), s1003.getRegisteredCreditHours());
        assertEquals(beforeSeats - 1, swe303.getAvailableSeats());
    }

    @Test
    void reg08_dropRestoresCreditsAndSeat() {
        Student s1003 = repository.findStudent("S1003");
        Course swe303 = repository.findCourse("SWE303");
        int initialCredits = s1003.getRegisteredCreditHours();
        int initialSeats = swe303.getAvailableSeats();

        assertTrue(registrationService.register(s1003, "SWE303"));
        assertTrue(registrationService.drop(s1003, "SWE303"));
        assertEquals(initialCredits, s1003.getRegisteredCreditHours());
        assertEquals(initialSeats, swe303.getAvailableSeats());
    }
}
