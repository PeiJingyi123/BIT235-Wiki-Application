package edu.bit235.wiki;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.transaction.annotation.Transactional;

import edu.bit235.wiki.service.UserService;

@SpringBootTest
@Transactional
class UserServiceTest {

    @Autowired
    private UserService userService;

    @Test
    void registrationRejectsBadInputAndAcceptsValidAccount() {
        assertEquals("Username must be at least 3 characters.",
                userService.register("ab", "pass123", "pass123"));
        assertEquals("Password must be at least 4 characters.",
                userService.register("newuser", "abc", "abc"));
        assertEquals("Passwords do not match.",
                userService.register("newuser", "pass123", "different"));
        assertEquals("That username is already taken. Choose another one.",
                userService.register("richard", "pass123", "pass123"));

        assertNull(userService.register("junituser", "pass123", "pass123"));
        assertTrue(userService.usernameExists("junituser"));
        assertTrue(userService.authenticate("junituser", "pass123"));
        assertFalse(userService.authenticate("junituser", "wrongpass"));
    }
}
