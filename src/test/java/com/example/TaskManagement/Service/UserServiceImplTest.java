
package com.example.TaskManagement.Service;

import com.example.TaskManagement.Exception.DuplicateResourceException;
import com.example.TaskManagement.Exception.ResourceNotFoundException;
import com.example.TaskManagement.Repository.UserRepository;
import com.example.TaskManagement.dto.UserDTO;
import com.example.TaskManagement.model.User;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class UserServiceImplTest {

    @Mock
    private UserRepository userRepository;

    @InjectMocks
    private UserServiceImpl userService;

    // Helper method to create UserDTO
    private UserDTO dto() {
        return new UserDTO("Hu", "hu@example.com");
    }

    // Helper method to create User
    private User user() {

        User user = new User("Hu", "hu@example.com");

        user.setId(1L);

        return user;
    }

    // Test creating user successfully
    @Test
    void createUser_success() {

        when(userRepository.existsByEmail("hu@example.com"))
                .thenReturn(false);

        when(userRepository.save(any(User.class)))
                .thenReturn(user());

        UserDTO result = userService.createUser(dto());

        assertEquals("Hu", result.getName());

        assertEquals(
                "hu@example.com",
                result.getEmail()
        );

        verify(userRepository).save(any(User.class));
    }

    // Test creating user with duplicate email
    @Test
    void createUser_duplicateEmail() {

        when(userRepository.existsByEmail("hu@example.com"))
                .thenReturn(true);

        assertThrows(
                DuplicateResourceException.class,
                () -> userService.createUser(dto())
        );

        verify(userRepository, never())
                .save(any(User.class));
    }

    // Test retrieving all users
    @Test
    void getAllUsers_success() {

        when(userRepository.findAll())
                .thenReturn(List.of(user()));

        List<UserDTO> result =
                userService.getAllUsers();

        assertEquals(1, result.size());

        assertEquals(
                "Hu",
                result.get(0).getName()
        );

        assertEquals(
                "hu@example.com",
                result.get(0).getEmail()
        );
    }

    // Test retrieving user by ID
    @Test
    void getUserById_success() {

        when(userRepository.findById(1L))
                .thenReturn(Optional.of(user()));

        UserDTO result =
                userService.getUserById(1L);

        assertEquals(
                "Hu",
                result.getName()
        );

        assertEquals(
                "hu@example.com",
                result.getEmail()
        );
    }

    // Test retrieving user when user does not exist
    @Test
    void getUserById_notFound() {

        when(userRepository.findById(99L))
                .thenReturn(Optional.empty());

        assertThrows(
                ResourceNotFoundException.class,
                () -> userService.getUserById(99L)
        );
    }

    // Test updating user with same email
    @Test
    void updateUser_successWithSameEmail() {

        User existing = user();

        when(userRepository.findById(1L))
                .thenReturn(Optional.of(existing));

        when(userRepository.existsByEmail("hu@example.com"))
                .thenReturn(true);

        when(userRepository.save(existing))
                .thenReturn(existing);

        UserDTO updated =
                new UserDTO("Hu Updated", "hu@example.com");

        UserDTO result =
                userService.updateUser(1L, updated);

        assertEquals(
                "Hu Updated",
                result.getName()
        );

        assertEquals(
                "hu@example.com",
                result.getEmail()
        );

        verify(userRepository).save(existing);
    }

    // Test updating user with duplicate email owned by another user
    @Test
    void updateUser_duplicateEmailOwnedByAnotherUser() {

        User existing = user();

        when(userRepository.findById(1L))
                .thenReturn(Optional.of(existing));

        when(userRepository.existsByEmail("other@example.com"))
                .thenReturn(true);

        UserDTO updated =
                new UserDTO("Hu", "other@example.com");

        assertThrows(
                DuplicateResourceException.class,
                () -> userService.updateUser(1L, updated)
        );

        verify(userRepository, never())
                .save(any(User.class));
    }

    // Test updating user when user does not exist
    @Test
    void updateUser_notFound() {

        when(userRepository.findById(99L))
                .thenReturn(Optional.empty());

        assertThrows(
                ResourceNotFoundException.class,
                () -> userService.updateUser(99L, dto())
        );
    }

    // Test deleting user successfully
    @Test
    void deleteUser_success() {

        User existing = user();

        when(userRepository.findById(1L))
                .thenReturn(Optional.of(existing));

        userService.deleteUser(1L);

        verify(userRepository).delete(existing);
    }

    // Test deleting user when user does not exist
    @Test
    void deleteUser_notFound() {

        when(userRepository.findById(99L))
                .thenReturn(Optional.empty());

        assertThrows(
                ResourceNotFoundException.class,
                () -> userService.deleteUser(99L)
        );

        verify(userRepository, never())
                .delete(any(User.class));
    }
}
