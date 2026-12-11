
package com.example.TaskManagement.Service;

import com.example.TaskManagement.Exception.ResourceNotFoundException;
import com.example.TaskManagement.Exception.DuplicateResourceException;
import com.example.TaskManagement.Repository.UserRepository;
import com.example.TaskManagement.dto.UserDTO;
import com.example.TaskManagement.model.User;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest
class UserServiceIntegrationTest {

    @Autowired
    private UserServiceImpl userService;

    @Autowired
    private UserRepository userRepository;

    // Test creating user successfully
    @Test
    @Transactional
    void createUser_success() {

        UserDTO request = new UserDTO(
                "Hu",
                "integration@example.com"
        );

        UserDTO result = userService.createUser(request);

        assertEquals("Hu", result.getName());
        assertEquals("integration@example.com", result.getEmail());

        User savedUser = userRepository
                .findByEmail("integration@example.com")
                .orElseThrow();

        assertEquals("Hu", savedUser.getName());
        assertEquals("integration@example.com", savedUser.getEmail());
    }

    // Test retrieving all users
    @Test
    @Transactional
    void getAllUsers_success() {

        User user1 = new User("Hu", "hu1@example.com");
        User user2 = new User("Rahul", "rahul1@example.com");

        userRepository.save(user1);
        userRepository.save(user2);

        List<UserDTO> result = userService.getAllUsers();

        assertEquals(2, result.size());
        assertEquals("Hu", result.get(0).getName());
        assertEquals("Rahul", result.get(1).getName());
    }

    // Test retrieving user by ID
    @Test
    @Transactional
    void getUserById_success() {

        User user = new User(
                "Hu",
                "getbyid@example.com"
        );

        User savedUser = userRepository.save(user);

        Long userId = savedUser.getId();

        UserDTO result = userService.getUserById(userId);

        assertEquals("Hu", result.getName());
        assertEquals("getbyid@example.com", result.getEmail());
    }

    // Test retrieving user when user does not exist
    @Test
    @Transactional
    void getUserById_notFound() {

        assertThrows(
                ResourceNotFoundException.class,
                () -> userService.getUserById(999L)
        );
    }

    // Test updating user successfully
    @Test
    @Transactional
    void updateUser_success() {

        User existingUser = new User(
                "Hu",
                "oldemail@example.com"
        );

        User savedUser = userRepository.save(existingUser);

        Long userId = savedUser.getId();

        UserDTO updatedRequest = new UserDTO(
                "Hu Updated",
                "newemail@example.com"
        );

        UserDTO result = userService.updateUser(
                userId,
                updatedRequest
        );

        assertEquals("Hu Updated", result.getName());
        assertEquals("newemail@example.com", result.getEmail());

        User updatedUser = userRepository
                .findById(userId)
                .orElseThrow();

        assertEquals("Hu Updated", updatedUser.getName());
        assertEquals("newemail@example.com", updatedUser.getEmail());
    }

    // Test deleting user successfully
    @Test
    @Transactional
    void deleteUser_success() {

        User user = new User(
                "Hu",
                "delete@example.com"
        );

        User savedUser = userRepository.save(user);

        Long userId = savedUser.getId();

        userService.deleteUser(userId);

        assertFalse(userRepository.existsById(userId));
    }

    // Test creating user with duplicate email
    @Test
    @Transactional
    void createUser_duplicateEmail() {

        User existingUser = new User(
                "Rahul",
                "duplicate@example.com"
        );

        userRepository.save(existingUser);

        UserDTO request = new UserDTO(
                "Hu",
                "duplicate@example.com"
        );

        assertThrows(
                DuplicateResourceException.class,
                () -> userService.createUser(request)
        );
    }

    // Test updating user when user does not exist
    @Test
    @Transactional
    void updateUser_notFound() {

        UserDTO request = new UserDTO(
                "Hu Updated",
                "updated@example.com"
        );

        assertThrows(
                ResourceNotFoundException.class,
                () -> userService.updateUser(999L, request)
        );
    }

    // Test updating user with another user's email
    @Test
    @Transactional
    void updateUser_duplicateEmail() {

        User user1 = new User(
                "Hu",
                "hu@example.com"
        );

        User user2 = new User(
                "Rahul",
                "rahul@example.com"
        );

        User savedUser1 = userRepository.save(user1);
        userRepository.save(user2);

        Long userId = savedUser1.getId();

        UserDTO request = new UserDTO(
                "Hu Updated",
                "rahul@example.com"
        );

        assertThrows(
                DuplicateResourceException.class,
                () -> userService.updateUser(userId, request)
        );
    }

    // Test deleting user when user does not exist
    @Test
    @Transactional
    void deleteUser_notFound() {

        assertThrows(
                ResourceNotFoundException.class,
                () -> userService.deleteUser(999L)
        );
    }
}
