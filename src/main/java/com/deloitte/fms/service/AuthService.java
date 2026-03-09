package com.deloitte.fms.service;

import com.deloitte.fms.dto.LoginRequestDto;
import com.deloitte.fms.dto.LoginResponseDto;
import com.deloitte.fms.dto.SignupRequestDto;
import com.deloitte.fms.dto.SignupResponseDto;

public interface AuthService {
    SignupResponseDto signup(SignupRequestDto requestDto);

    LoginResponseDto login(LoginRequestDto requestDto);
}
