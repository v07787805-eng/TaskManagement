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

    @Mock private UserRepository userRepository;
    @InjectMocks private UserServiceImpl userService;

    private UserDTO dto() {
        return new UserDTO(1L, "Hu", "hu@example.com");
    }

    private User user() {
        User user = new User("Hu", "hu@example.com");
        user.setId(1L);
        return user;
    }

    @Test
    void createUser_success() {
        when(userRepository.existsByEmail("hu@example.com")).thenReturn(false);
        when(userRepository.save(any(User.class))).thenReturn(user());

        UserDTO result = userService.createUser(dto());

        assertEquals(1L, result.getId());
        assertEquals("Hu", result.getName());
        verify(userRepository).save(any(User.class));
    }

    @Test
    void createUser_duplicateEmail() {
        when(userRepository.existsByEmail("hu@example.com")).thenReturn(true);
        assertThrows(DuplicateResourceException.class, () -> userService.createUser(dto()));
        verify(userRepository, never()).save(any(User.class));
    }

    @Test
    void getAllUsers_success() {
        when(userRepository.findAll()).thenReturn(List.of(user()));
        assertEquals(1, userService.getAllUsers().size());
    }

    @Test
    void getUserById_success() {
        when(userRepository.findById(1L)).thenReturn(Optional.of(user()));
        assertEquals("Hu", userService.getUserById(1L).getName());
    }

    @Test
    void getUserById_notFound() {
        when(userRepository.findById(99L)).thenReturn(Optional.empty());
        assertThrows(ResourceNotFoundException.class, () -> userService.getUserById(99L));
    }

    @Test
    void updateUser_successWithSameEmail() {
        User existing = user();
        when(userRepository.findById(1L)).thenReturn(Optional.of(existing));
        when(userRepository.existsByEmail("hu@example.com")).thenReturn(true);
        when(userRepository.save(existing)).thenReturn(existing);

        UserDTO updated = new UserDTO(1L, "Hu Updated", "hu@example.com");
        UserDTO result = userService.updateUser(1L, updated);

        assertEquals("Hu Updated", result.getName());
        verify(userRepository).save(existing);
    }

    @Test
    void updateUser_duplicateEmailOwnedByAnotherUser() {
        User existing = user();
        when(userRepository.findById(1L)).thenReturn(Optional.of(existing));
        when(userRepository.existsByEmail("other@example.com")).thenReturn(true);

        UserDTO updated = new UserDTO(1L, "Hu", "other@example.com");
        assertThrows(DuplicateResourceException.class,
                () -> userService.updateUser(1L, updated));
        verify(userRepository, never()).save(any(User.class));
    }

    @Test
    void updateUser_notFound() {
        when(userRepository.findById(99L)).thenReturn(Optional.empty());
        assertThrows(ResourceNotFoundException.class,
                () -> userService.updateUser(99L, dto()));
    }

    @Test
    void deleteUser_success() {
        User existing = user();
        when(userRepository.findById(1L)).thenReturn(Optional.of(existing));
        userService.deleteUser(1L);
        verify(userRepository).delete(existing);
    }

    @Test
    void deleteUser_notFound() {
        when(userRepository.findById(99L)).thenReturn(Optional.empty());
        assertThrows(ResourceNotFoundException.class, () -> userService.deleteUser(99L));
        verify(userRepository, never()).delete(any(User.class));
    }
}

