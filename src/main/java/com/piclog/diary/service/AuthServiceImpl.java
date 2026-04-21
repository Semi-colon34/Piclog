package com.piclog.diary.service;

import com.piclog.diary.domain.entity.User;
import com.piclog.diary.domain.dto.auth.SignupRequestDto;
import com.piclog.diary.domain.dto.auth.LoginRequestDto;
import com.piclog.diary.domain.dto.auth.LoginResponseDto;
import com.piclog.diary.exception.DuplicateResourceException;
import com.piclog.diary.repository.UserRepository;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

@Service
public class AuthServiceImpl implements AuthService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    public AuthServiceImpl(UserRepository userRepository,
                           PasswordEncoder passwordEncoder) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @Override
    public void signup(SignupRequestDto request) {

        if (userRepository.existsById(request.getId())) {
            throw new DuplicateResourceException("DUPLICATE_ID", "ID already exists");
        }

        if (userRepository.existsByEmail(request.getEmail())) {
            throw new DuplicateResourceException("DUPLICATE_EMAIL", "Email already exists");
        }

        String encodedPwd = passwordEncoder.encode(request.getPwd());

        User user = new User();
        user.setId(request.getId());
        user.setEmail(request.getEmail());
        user.setPwd(encodedPwd);

        userRepository.save(user);
    }

    @Override
    public LoginResponseDto login(LoginRequestDto request) {

        User user = userRepository.findByEmail(request.getEmail())
                .orElseThrow(() -> new RuntimeException("User not found"));

        if (!passwordEncoder.matches(request.getPwd(), user.getPwd())) {
            throw new RuntimeException("Invalid password");
        }

        String token = "temp-token";

        return new LoginResponseDto(token, user.getId(), user.getEmail());
    }
}