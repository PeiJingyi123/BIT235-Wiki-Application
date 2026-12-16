package edu.bit235.wiki;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import edu.bit235.wiki.service.AdminService;

@SpringBootTest
class AdminServiceTest {

    @Autowired
    private AdminService adminService;

    @Test
    void hashedPasswordIsNotPlainTextAndIsDifferentEachTime() {
        String hash1 = adminService.hashPassword("secret123");
        String hash2 = adminService.hashPassword("secret123");

        assertNotEquals("secret123", hash1);

        assertNotEquals(hash1, hash2);
        assertTrue(hash1.startsWith("$2"));
    }

    @Test
    void authenticateAcceptsCorrectCredentialsAndRejectsWrongOnes() {

        assertTrue(adminService.authenticate("1", "1"),
                "Correct username/password must be accepted");
        assertEquals(false, adminService.authenticate("1", "wrong"),
                "Wrong password must be rejected");
        assertEquals(false, adminService.authenticate("ghost", "1"),
                "Unknown username must be rejected");
        assertEquals(false, adminService.authenticate("  ", "1"),
                "Blank username must be rejected");
    }
}
