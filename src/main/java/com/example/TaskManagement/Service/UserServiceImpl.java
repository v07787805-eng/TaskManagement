
package com.example.TaskManagement.Service;

import com.example.TaskManagement.dto.UserDTO;
import com.example.TaskManagement.Exception.DuplicateResourceException;
import com.example.TaskManagement.Exception.ResourceNotFoundException;
import com.example.TaskManagement.model.User;
import com.example.TaskManagement.Repository.UserRepository;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class UserServiceImpl implements UserService {

    private final UserRepository userRepository;

    public UserServiceImpl(UserRepository userRepository) {
        this.userRepository = userRepository;
    }

    // CREATE USER
    @Override
    @Transactional
    public UserDTO createUser(UserDTO dto) {

        if (userRepository.existsByEmail(dto.getEmail())) {
            throw new DuplicateResourceException(
                    "Email already exists: " + dto.getEmail()
            );
        }

        User user = new User();

        user.setName(dto.getName());
        user.setEmail(dto.getEmail());

        User savedUser = userRepository.save(user);

        return convertToDTO(savedUser);
    }

    // GET ALL USERS
    @Override
    @Transactional(readOnly = true)
    public List<UserDTO> getAllUsers() {

        return userRepository.findAll()
                .stream()
                .map(this::convertToDTO)
                .toList();
    }

    // GET USER BY ID
    @Override
    @Transactional(readOnly = true)
    public UserDTO getUserById(Long id) {

        User user = userRepository.findById(id)
                .orElseThrow(() ->
                        new ResourceNotFoundException(
                                "User not found with ID: " + id
                        )
                );

        return convertToDTO(user);
    }

    // UPDATE USER
    @Override
    @Transactional
    public UserDTO updateUser(Long id, UserDTO dto) {

        User user = userRepository.findById(id)
                .orElseThrow(() ->
                        new ResourceNotFoundException(
                                "User not found with ID: " + id
                        )
                );

        // Check whether the email belongs to another user
        if (userRepository.existsByEmail(dto.getEmail())
                && !user.getEmail().equals(dto.getEmail())) {

            throw new DuplicateResourceException(
                    "Email already exists: " + dto.getEmail()
            );
        }

        user.setName(dto.getName());
        user.setEmail(dto.getEmail());

        User updatedUser = userRepository.save(user);

        return convertToDTO(updatedUser);
    }

    // DELETE USER
    @Override
    @Transactional
    public void deleteUser(Long id) {

        User user = userRepository.findById(id)
                .orElseThrow(() ->
                        new ResourceNotFoundException(
                                "User not found with ID: " + id
                        )
                );

        userRepository.delete(user);
    }

    // ENTITY TO DTO CONVERSION
    // ENTITY TO DTO CONVERSION
    private UserDTO convertToDTO(User user) {

        return new UserDTO(
                user.getName(),
                user.getEmail()
        );
    }
}
