package com.springboot.service;
 
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.springboot.dto.UserDTO;
import com.springboot.entity.UserEntity;
import com.springboot.exception.EmailAlreadyExistsException;
import com.springboot.mapper.UserMapper;
import com.springboot.repository.UserRepository;

import javax.naming.AuthenticationException;

@Service
@RequiredArgsConstructor
@Transactional
public class AuthService {

    private final UserRepository userRepository;
    private final UserMapper userMapper;

    public UserDTO authenticate(String email, String password) throws AuthenticationException {
        UserEntity user = userRepository.findByUserEmail(email)
                .orElseThrow(() -> new AuthenticationException("User not found with email: " + email));

        if (!user.getUserPassword().equals(password)) {
            throw new AuthenticationException("Invalid password");
        }
        if (user.getUserStatus() == UserEntity.UserStatus.Banned) {
            throw new AuthenticationException("Account is banned");
        }
        return userMapper.toDTO(user);
    }

    public UserDTO register(String userName, String email, String password) {
        if (userRepository.existsByUserEmail(email)) {
            throw new EmailAlreadyExistsException("Email already registered: " + email);
        }
        UserEntity user = new UserEntity();
        user.setUserName(userName);
        user.setUserEmail(email);
        user.setUserPassword(password);
        user.setUserRole(UserEntity.UserRole.User);
        user.setUserStatus(UserEntity.UserStatus.Active);
        UserEntity saved = userRepository.save(user);
        return userMapper.toDTO(saved);
    }

    public boolean isEmailRegistered(String email) {
        return userRepository.existsByUserEmail(email);
    }
}