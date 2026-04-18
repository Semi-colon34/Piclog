package com.piclog.diary.service;

import com.piclog.diary.domain.dto.auth.LoginRequestDto;
import com.piclog.diary.domain.dto.auth.LoginResponseDto;
import com.piclog.diary.domain.dto.auth.SignupRequestDto;

public interface AuthService {

    void signup(SignupRequestDto request);

    LoginResponseDto login(LoginRequestDto request);
}
