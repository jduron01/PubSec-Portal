package com.larst.portal.services;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.AuthenticationException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.larst.portal.dto.AuthResponseDto;
import com.larst.portal.dto.LoginDto;
import com.larst.portal.dto.SignupDto;
import com.larst.portal.dto.UserGetDto;
import com.larst.portal.exceptions.UserAlreadyExistsException;
import com.larst.portal.exceptions.UserNotAuthorizedException;
import com.larst.portal.mapper.Mapper;
import com.larst.portal.models.User;
import com.larst.portal.repositories.UserRepository;

@Service
public class AuthService {

    @Autowired
    private JwtService jwtService;

    @Autowired
    private AuthenticationManager authenticationManager;

    @Autowired
    private PasswordEncoder passwordEncoder;

    @Autowired
    private UserRepository userRepository;

    private static final Logger logger = LoggerFactory.getLogger(AuthService.class);

    @Transactional
    public AuthResponseDto signup(SignupDto userPostDto) {
        if (userRepository.existsByEmail(userPostDto.getEmail())) {
            throw new UserAlreadyExistsException("User already exists with email: " + userPostDto.getEmail());
        }

        String passwordHash = passwordEncoder.encode(userPostDto.getPassword());
        User user = Mapper.mapToUser(userPostDto);
        user.setPassword(passwordHash);
        User savedUser = userRepository.save(user);
        String token = jwtService.generateAccessToken(savedUser);
        UserGetDto userGetDto = Mapper.mapToUserGetDto(userRepository.save(savedUser));

        return new AuthResponseDto(token, userGetDto);
    }

    public AuthResponseDto login(LoginDto dto) {
        logger.info("Login attempt for email: {}", dto.getEmail());

        try {
            Authentication authentication = authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(
                    dto.getEmail(),
                    dto.getPassword()
                )
            );
            User user = (User) authentication.getPrincipal();
            String token = jwtService.generateAccessToken(user);
            UserGetDto userGetDto = Mapper.mapToUserGetDto(user);
            logger.info("User authenticated successfully: {}", user.getUsername());
            return new AuthResponseDto(token, userGetDto);
        } catch (AuthenticationException e) {
            logger.error("Authentication failed for email: {}", dto.getEmail());
            throw new UserNotAuthorizedException(e.getMessage());
        }
    }

}
