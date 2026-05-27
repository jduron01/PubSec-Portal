package com.larst.portal.services;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.larst.portal.dto.UserGetDto;
import com.larst.portal.dto.UserPatchDto;
import com.larst.portal.enums.UserRole;
import com.larst.portal.exceptions.InvalidEnumValueException;
import com.larst.portal.exceptions.ResourceNotFoundException;
import com.larst.portal.exceptions.UserAlreadyExistsException;
import com.larst.portal.exceptions.UserNotAuthorizedException;
import com.larst.portal.mapper.Mapper;
import com.larst.portal.models.User;
import com.larst.portal.repositories.UserRepository;

@Service
public class UserService {

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private PasswordEncoder passwordEncoder;

    public List<UserGetDto> getAllUsers() {
        return userRepository.findAll()
            .stream()
            .map(Mapper::mapToUserGetDto)
            .toList();
    }

    public UserGetDto getUserById(Long userId) {
        User user = userRepository.findById(userId)
            .orElseThrow(() -> new ResourceNotFoundException("User not found with ID: " + userId));
        return Mapper.mapToUserGetDto(user);
    }

    public UserGetDto getUserByEmail(String email) {
        User user = userRepository.findByEmail(email)
            .orElseThrow(() -> new ResourceNotFoundException("User not found with email: " + email));
        return Mapper.mapToUserGetDto(user);
    }

    @Transactional
    public UserGetDto updateUser(Long userId, UserPatchDto dto) {
        User currentUser = (User) SecurityContextHolder.getContext()
            .getAuthentication()
            .getPrincipal();

        if (!currentUser.getId().equals(userId) && currentUser.getRole() != UserRole.ADMIN) {
            throw new UserNotAuthorizedException("You are not authorized to update this user");
        }

        User user = userRepository.findById(userId)
            .orElseThrow(() -> new ResourceNotFoundException("User not found with ID: " + userId));

        if (dto.getEmail() != null && !dto.getEmail().isBlank()) {
            if (userRepository.existsByEmail(dto.getEmail())) {
                throw new UserAlreadyExistsException("User already exists with email: " + dto.getEmail());
            }

            user.setUsername(dto.getEmail());
        }

        if (dto.getPassword() != null && !dto.getPassword().isBlank()) {
            String passwordHash = passwordEncoder.encode(dto.getPassword());
            user.setPassword(passwordHash);
        }

        if (dto.getFullName() != null && !dto.getFullName().isBlank()) {
            user.setFullName(dto.getFullName());
        }

        if (dto.getPhoneNumber() != null && !dto.getPhoneNumber().isBlank()) {
            user.setPhoneNumber(dto.getPhoneNumber());
        }

        if (dto.getRole() != null && !dto.getRole().isBlank()) {
            UserRole role;

            try {
                role = UserRole.valueOf(dto.getRole());
            } catch (IllegalArgumentException e) {
                throw new InvalidEnumValueException("Invalid role value: " + dto.getRole());
            }

            user.setRole(role);
        }

        return Mapper.mapToUserGetDto(userRepository.save(user));
    }

    @Transactional
    public void deleteUser(Long userId) {
        User currentUser = (User) SecurityContextHolder.getContext()
            .getAuthentication()
            .getPrincipal();

        if (!currentUser.getId().equals(userId) && currentUser.getRole() != UserRole.ADMIN) {
            throw new UserNotAuthorizedException("You are not authorized to delete this user");
        }

        User user = userRepository.findById(userId)
            .orElseThrow(() -> new ResourceNotFoundException("User not found with ID: " + userId));
        user.setIsActive(false);
        userRepository.save(user);
    }

}
