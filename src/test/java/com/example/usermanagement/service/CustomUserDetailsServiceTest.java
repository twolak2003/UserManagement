package com.example.usermanagement.service;

import com.example.usermanagement.model.User;
import com.example.usermanagement.repository.UserRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UsernameNotFoundException;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.when;

// Use MockitoExtension to enable Mockito annotations for JUnit 5
@ExtendWith(MockitoExtension.class)
class CustomUserDetailsServiceTest {

    // 1. Mock the Dependency (The Repository)
    @Mock
    private UserRepository userRepository;

    // 2. Inject the Mocks into the Class Under Test
    @InjectMocks
    private CustomUserDetailsService customUserDetailsService;

    // Define constant test data
    private final String TEST_EMAIL = "test@example.com";
    private final String TEST_PASSWORD_HASH = "$2a$10$HASHEDPASSWORD";
    private User testUser;

    @BeforeEach
    void setUp() {
        // Initialize the test user object used in successful scenarios
        testUser = new User();
        // Assuming your User entity has setters or is built via a constructor
        testUser.setId(1L);
        testUser.setEmail(TEST_EMAIL);
        testUser.setPassword(TEST_PASSWORD_HASH);
        testUser.setRole("ROLE_USER");
    }

    // --- TEST SCENARIO 1: Successful User Loading ---

    @Test
    void loadUserByUsername_UserExists_ShouldReturnUserDetails() {
        // ARRANGE: Define the behavior of the mocked dependency
        // When findByEmail is called with the test email, return the Optional containing the test user
        when(userRepository.findByEmail(TEST_EMAIL)).thenReturn(Optional.of(testUser));

        // ACT: Execute the method under test
        UserDetails userDetails = customUserDetailsService.loadUserByUsername(TEST_EMAIL);

        // ASSERT: Verify the result
        assertNotNull(userDetails, "UserDetails should not be null.");
        assertEquals(TEST_EMAIL, userDetails.getUsername(), "Username (email) should match the input.");
        assertEquals(TEST_PASSWORD_HASH, userDetails.getPassword(), "Password hash should match the one from the database.");

        // Check authority/role
        assertTrue(userDetails.getAuthorities().stream()
                .anyMatch(a -> a.getAuthority().equals("ROLE_USER")), "User should have the ROLE_USER authority.");
    }

    // --- TEST SCENARIO 2: User Not Found ---

    @Test
    void loadUserByUsername_UserDoesNotExist_ShouldThrowException() {
        // ARRANGE: Define the behavior of the mocked dependency
        // When findByEmail is called with any string, return an empty Optional
        when(userRepository.findByEmail(anyString())).thenReturn(Optional.empty());

        // ACT & ASSERT: Verify that the expected exception is thrown
        // The service should throw UsernameNotFoundException when the Optional is empty
        Exception exception = assertThrows(UsernameNotFoundException.class, () -> {
            customUserDetailsService.loadUserByUsername("nonexistent@example.com");
        });

        // ASSERT: Optionally verify the exception message
        String expectedMessage = "User not found with email: nonexistent@example.com";
        String actualMessage = exception.getMessage();

        assertTrue(actualMessage.contains(expectedMessage), "Exception message should indicate user not found.");
    }
}