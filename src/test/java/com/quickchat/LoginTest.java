/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.quickchat;


import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

/**
 * LoginTest — Part 1 Unit Tests
 *
 * Tests all Login methods using the exact test data from the POE rubric.
 * Uses assertEquals (check exact messages) and assertTrue/assertFalse (check boolean results).
 */
public class LoginTest {

    private Login login;

    /**
     * @BeforeEach runs before EVERY test method.
     * Creates a fresh Login object and registers a valid test user.
     */
    @BeforeEach
    public void setUp() {
        login = new Login();
        // Register a known-good user so login tests have data to check against
        login.registerUser("John", "Doe", "kyl_1", "Ch&&sec@ke99!", "+27838968976");
    }

    // ════════════════════════════════════════════════════════════════════════
    //  USERNAME TESTS
    // ════════════════════════════════════════════════════════════════════════

    /** Username "kyl_1" — has underscore, length 5 — should return TRUE */
    @Test
    public void testUsernameCorrectlyFormatted() {
        assertTrue(login.checkUserName("kyl_1"),
                "kyl_1 should be valid (has _ and is 5 chars)");
    }

    /** Username "kyle!!!!!!!" — no underscore, too long — should return FALSE */
    @Test
    public void testUsernameIncorrectlyFormatted() {
        assertFalse(login.checkUserName("kyle!!!!!!!"),
                "kyle!!!!!!! should be invalid (no _ and too long)");
    }

    /** Full registration message for bad username */
    @Test
    public void testUsernameErrorMessage() {
        Login fresh = new Login();
        String result = fresh.registerUser("Tom", "Smith",
                "kyle!!!!!!!", "Ch&&sec@ke99!", "+27838968976");
        assertTrue(result.contains(
                "Username is not correctly formatted; please ensure that your username "
                + "contains an underscore and is no more than five characters in length."));
    }

    // ════════════════════════════════════════════════════════════════════════
    //  PASSWORD TESTS
    // ════════════════════════════════════════════════════════════════════════

    /** "Ch&&sec@ke99!" meets all complexity rules — should return TRUE */
    @Test
    public void testPasswordMeetsComplexity() {
        assertTrue(login.checkPasswordComplexity("Ch&&sec@ke99!"),
                "Ch&&sec@ke99! should pass all complexity rules");
    }

    /** Check the success message */
    @Test
    public void testPasswordSuccessMessage() {
        Login fresh = new Login();
        String result = fresh.registerUser("Ann", "Lee",
                "a_nn1", "Ch&&sec@ke99!", "+27838968976");
        assertTrue(result.contains("Password successfully captured."));
    }

    /** "password" — no uppercase, no digit, no special char — should return FALSE */
    @Test
    public void testPasswordDoesNotMeetComplexity() {
        assertFalse(login.checkPasswordComplexity("password"),
                "'password' should fail — no uppercase, digit, or special char");
    }

    /** Check the failure message */
    @Test
    public void testPasswordFailureMessage() {
        Login fresh = new Login();
        String result = fresh.registerUser("Ann", "Lee",
                "a_nn1", "password", "+27838968976");
        assertTrue(result.contains(
                "Password is not correctly formatted; please ensure that the password "
                + "contains at least eight characters, a capital letter, a number, "
                + "and a special character."));
    }

    // ════════════════════════════════════════════════════════════════════════
    //  CELL PHONE TESTS
    // ════════════════════════════════════════════════════════════════════════

    /** "+27838968976" — starts with + and has correct length — TRUE */
    @Test
    public void testCellPhoneCorrectlyFormatted() {
        assertTrue(login.checkCellPhoneNumber("+27838968976"),
                "+27838968976 should be valid");
    }

    /** Success message check */
    @Test
    public void testCellPhoneSuccessMessage() {
        Login fresh = new Login();
        String result = fresh.registerUser("Ann", "Lee",
                "a_nn1", "Ch&&sec@ke99!", "+27838968976");
        assertTrue(result.contains("Cell phone number successfully added."));
    }

    /** "08966553" — no international code, too short — FALSE */
    @Test
    public void testCellPhoneIncorrectlyFormatted() {
        assertFalse(login.checkCellPhoneNumber("08966553"),
                "08966553 should be invalid — no + code and too short");
    }

    /** Failure message check */
    @Test
    public void testCellPhoneFailureMessage() {
        Login fresh = new Login();
        String result = fresh.registerUser("Ann", "Lee",
                "a_nn1", "Ch&&sec@ke99!", "08966553");
        assertTrue(result.contains(
                "Cell phone number incorrectly formatted or does not contain international code."));
    }

    // ════════════════════════════════════════════════════════════════════════
    //  LOGIN TESTS
    // ════════════════════════════════════════════════════════════════════════

    /** Correct credentials — loginUser() must return TRUE */
    @Test
    public void testLoginSuccessful() {
        assertTrue(login.loginUser("kyl_1", "Ch&&sec@ke99!"),
                "Login should succeed with correct credentials");
    }

    /** Wrong credentials — loginUser() must return FALSE */
    @Test
    public void testLoginFailed() {
        assertFalse(login.loginUser("kyl_1", "wrongpassword"),
                "Login should fail with wrong password");
    }

    /** Correct login — check the exact welcome message */
    @Test
    public void testLoginSuccessMessage() {
        assertEquals(
            "Welcome John, Doe it is great to see you again.",
            login.returnLoginStatus("kyl_1", "Ch&&sec@ke99!")
        );
    }

    /** Wrong login — check the exact error message */
    @Test
    public void testLoginFailedMessage() {
        assertEquals(
            "Username or password incorrect, please try again.",
            login.returnLoginStatus("kyl_1", "wrongpassword")
        );
    }
}
