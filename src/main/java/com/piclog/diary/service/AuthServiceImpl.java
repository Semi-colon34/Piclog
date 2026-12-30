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
            throw new DuplicateResourceException(
                    "DUPLICATE_ID",
                    "이미 사용 중인 아이디입니다."
            );
        }

        if (userRepository.existsByEmail(request.getEmail())) {
            throw new DuplicateResourceException(
                    "DUPLICATE_EMAIL",
                    "이미 가입된 이메일입니다."
            );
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
                        new UnauthorizedException(
                                "INVALID_CREDENTIALS",
                                "이메일 또는 비밀번호가 올바르지 않습니다."
                        ));

        if (!passwordEncoder.matches(request.getPwd(), user.getPwd())) {
            throw new UnauthorizedException(
                    "INVALID_CREDENTIALS",
                    "이메일 또는 비밀번호가 올바르지 않습니다."
            );
        }

        String token = jwtTokenProvider.createToken(user.getId());

        return new LoginResponseDto(token, user.getId(), user.getEmail());
    }
}