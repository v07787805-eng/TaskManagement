
package com.example.TaskManagement.controller;

import com.example.TaskManagement.Controller.UserController;
import com.example.TaskManagement.Service.UserService;
import com.example.TaskManagement.dto.UserDTO;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;

import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class UserControllerTest {

    @Mock
    private UserService userService;

    @InjectMocks
    private UserController userController;

    // Helper method to create UserDTO
    private UserDTO createUserDTO() {

        UserDTO dto = new UserDTO();

        dto.setName("Hu");
        dto.setEmail("hu@example.com");

        return dto;
    }

    // Test createUser()
    @Test
    void createUser_success() {

        UserDTO requestDTO = createUserDTO();
        UserDTO responseDTO = createUserDTO();

        when(userService.createUser(requestDTO))
                .thenReturn(responseDTO);

        ResponseEntity<UserDTO> response =
                userController.createUser(requestDTO);

        assertEquals(
                HttpStatus.CREATED,
                response.getStatusCode()
        );

        assertNotNull(response.getBody());

        assertEquals(
                "Hu",
                response.getBody().getName()
        );

        assertEquals(
                "hu@example.com",
                response.getBody().getEmail()
        );

        verify(userService, times(1))
                .createUser(requestDTO);
    }

    // Test getAllUsers()
    @Test
    void getAllUsers_success() {

        UserDTO user1 = createUserDTO();

        UserDTO user2 = new UserDTO();
        user2.setName("John");
        user2.setEmail("john@example.com");

        List<UserDTO> users = List.of(user1, user2);

        when(userService.getAllUsers())
                .thenReturn(users);

        ResponseEntity<List<UserDTO>> response =
                userController.getAllUsers();

        assertEquals(
                HttpStatus.OK,
                response.getStatusCode()
        );

        assertNotNull(response.getBody());

        assertEquals(
                2,
                response.getBody().size()
        );

        assertEquals(
                "Hu",
                response.getBody().get(0).getName()
        );

        assertEquals(
                "John",
                response.getBody().get(1).getName()
        );

        verify(userService, times(1))
                .getAllUsers();
    }

    // Test getUserById()
    @Test
    void getUserById_success() {

        UserDTO dto = createUserDTO();

        when(userService.getUserById(1L))
                .thenReturn(dto);

        ResponseEntity<UserDTO> response =
                userController.getUserById(1L);

        assertEquals(
                HttpStatus.OK,
                response.getStatusCode()
        );

        assertNotNull(response.getBody());

        assertEquals(
                "Hu",
                response.getBody().getName()
        );

        assertEquals(
                "hu@example.com",
                response.getBody().getEmail()
        );

        verify(userService, times(1))
                .getUserById(1L);
    }

    // Test updateUser()
    @Test
    void updateUser_success() {

        UserDTO requestDTO = createUserDTO();

        UserDTO responseDTO = new UserDTO();
        responseDTO.setName("Updated Hu");
        responseDTO.setEmail("updated@example.com");

        when(userService.updateUser(1L, requestDTO))
                .thenReturn(responseDTO);

        ResponseEntity<UserDTO> response =
                userController.updateUser(1L, requestDTO);

        assertEquals(
                HttpStatus.OK,
                response.getStatusCode()
        );

        assertNotNull(response.getBody());

        assertEquals(
                "Updated Hu",
                response.getBody().getName()
        );

        assertEquals(
                "updated@example.com",
                response.getBody().getEmail()
        );

        verify(userService, times(1))
                .updateUser(1L, requestDTO);
    }

    // Test deleteUser()
    @Test
    void deleteUser_success() {

        doNothing()
                .when(userService)
                .deleteUser(1L);

        ResponseEntity<String> response =
                userController.deleteUser(1L);

        assertEquals(
                HttpStatus.OK,
                response.getStatusCode()
        );

        assertEquals(
                "User deleted successfully",
                response.getBody()
        );

        verify(userService, times(1))
                .deleteUser(1L);
    }
}
