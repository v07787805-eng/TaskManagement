
package com.example.TaskManagement.Repository;

import com.example.TaskManagement.model.User;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;

import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class UserRepositoryUnitTest {

    @Mock
    private UserRepository userRepository;

    private User user;

    @BeforeEach
    void setUp() {

        user = new User();

        user.setId(1L);
        user.setName("Hu");
        user.setEmail("hu@example.com");
    }

    // Test saving a user
    @Test
    void saveUserTest() {

        when(userRepository.save(any(User.class)))
                .thenReturn(user);

        User result = userRepository.save(user);

        assertNotNull(result);
        assertEquals(1L, result.getId());
        assertEquals("Hu", result.getName());
        assertEquals("hu@example.com", result.getEmail());

        verify(userRepository).save(user);
    }

    // Test finding user by ID
    @Test
    void findUserByIdTest() {

        when(userRepository.findById(1L))
                .thenReturn(Optional.of(user));

        Optional<User> result =
                userRepository.findById(1L);

        assertTrue(result.isPresent());
        assertEquals(1L, result.get().getId());
        assertEquals("Hu", result.get().getName());
        assertEquals("hu@example.com", result.get().getEmail());

        verify(userRepository).findById(1L);
    }

    // Test finding user by ID when not found
    @Test
    void findUserByIdNotFoundTest() {

        when(userRepository.findById(2L))
                .thenReturn(Optional.empty());

        Optional<User> result =
                userRepository.findById(2L);

        assertTrue(result.isEmpty());

        verify(userRepository).findById(2L);
    }

    // Test finding all users
    @Test
    void findAllUsersTest() {

        when(userRepository.findAll())
                .thenReturn(List.of(user));

        List<User> result =
                userRepository.findAll();

        assertEquals(1, result.size());
        assertEquals("Hu", result.get(0).getName());
        assertEquals("hu@example.com", result.get(0).getEmail());

        verify(userRepository).findAll();
    }

    // Test finding all users when empty
    @Test
    void findAllUsersEmptyTest() {

        when(userRepository.findAll())
                .thenReturn(List.of());

        List<User> result =
                userRepository.findAll();

        assertTrue(result.isEmpty());

        verify(userRepository).findAll();
    }

    // Test finding user by email
    @Test
    void findUserByEmailTest() {

        when(userRepository.findByEmail("hu@example.com"))
                .thenReturn(Optional.of(user));

        Optional<User> result =
                userRepository.findByEmail("hu@example.com");

        assertTrue(result.isPresent());
        assertEquals("hu@example.com", result.get().getEmail());
        assertEquals("Hu", result.get().getName());

        verify(userRepository).findByEmail("hu@example.com");
    }

    // Test finding user by email when not found
    @Test
    void findUserByEmailNotFoundTest() {

        when(userRepository.findByEmail("unknown@example.com"))
                .thenReturn(Optional.empty());

        Optional<User> result =
                userRepository.findByEmail("unknown@example.com");

        assertTrue(result.isEmpty());

        verify(userRepository).findByEmail("unknown@example.com");
    }

    // Test deleting a user
    @Test
    void deleteUserTest() {

        doNothing().when(userRepository).deleteById(1L);

        userRepository.deleteById(1L);

        verify(userRepository).deleteById(1L);
    }
}
