package com.piclog.diary.service;

import com.piclog.diary.domain.entity.User;
import com.piclog.diary.domain.dto.auth.SignupRequestDto;
import com.piclog.diary.domain.dto.auth.LoginRequestDto;
import com.piclog.diary.domain.dto.auth.LoginResponseDto;
import com.piclog.diary.exception.DuplicateResourceException;
import com.piclog.diary.exception.UnauthorizedException;
import com.piclog.diary.repository.UserRepository;
import com.piclog.diary.security.jwt.JwtTokenProvider;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

@Service
public class AuthServiceImpl implements AuthService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    private final JwtTokenProvider jwtTokenProvider;

    public AuthServiceImpl(UserRepository userRepository,
                           PasswordEncoder passwordEncoder,
                           JwtTokenProvider jwtTokenProvider) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
        this.jwtTokenProvider = jwtTokenProvider;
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
                .orElseThrow(() ->
                        new UnauthorizedException("USER_NOT_FOUND", "User not found"));

        if (!passwordEncoder.matches(request.getPwd(), user.getPwd())) {
            throw new UnauthorizedException("INVALID_CREDENTIALS", "Invalid email or password");
        }

        String token = jwtTokenProvider.createToken(user.getId());

        return new LoginResponseDto(token, user.getId(), user.getEmail());
    }
}