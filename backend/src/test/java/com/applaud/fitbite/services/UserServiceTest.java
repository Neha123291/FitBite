package com.applaud.fitbite.services;

import com.applaud.fitbite.model.User;
import com.applaud.fitbite.repository.UserRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Arrays;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class UserServiceTest {

    @Mock
    private UserRepository userRepository;

    @InjectMocks
    private UserService userService;

    private User user1;
    private User user2;
    final int EXPECTED_USER_COUNT = 2;

    @BeforeEach
    void setUp() {
        user1 = new User();
        user1.setUsername("erica james");
        user1.setEmail("ericaj@example.com");

        user2 = new User();
        user2.setUsername("erica james");
        user2.setEmail("ericaj@example.com");
    }

    /** Test should return all users
     *
     */
    @Test
    void allUsers_ShouldReturnUserList() {

        when(userRepository.findAll()).thenReturn(Arrays.asList(user1, user2));

        List<User> result = userService.allUsers();

        assertEquals(EXPECTED_USER_COUNT, result.size());
        assertEquals("erica james", result.get(0).getUsername());
        verify(userRepository, times(1)).findAll();
    }


    /** Test should return user by email
     *
     */
    @Test
    void getUserByEmail_ValidEmail_ShouldReturnUser() {
        when(userRepository.findByEmail("ericaj@example.com")).thenReturn(Optional.of(user1));

        User result = userService.getUserByEmail("ericaj@example.com");

        assertNotNull(result);
        assertEquals("erica james", result.getUsername());
        verify(userRepository, times(1)).findByEmail("ericaj@example.com");
    }

    /** Test should return user by username
     *
     */
    @Test
    void getUserByUsername_ValidUsername_ShouldReturnUser() {
        when(userRepository.findUserByUsername("erica james")).thenReturn(Optional.of(user2));

        User result = userService.getUserByUsername("erica james");

        assertNotNull(result);
        assertEquals("ericaj@example.com", result.getEmail());
        verify(userRepository, times(1)).findUserByUsername("erica james");
    }

}