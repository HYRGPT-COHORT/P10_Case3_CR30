package com.deloitte.fms.service.impl;

import java.util.Locale;

import org.springframework.stereotype.Service;

import com.deloitte.fms.dao.UserDao;
import com.deloitte.fms.dto.LoginRequestDto;
import com.deloitte.fms.dto.LoginResponseDto;
import com.deloitte.fms.dto.SignupRequestDto;
import com.deloitte.fms.dto.SignupResponseDto;
import com.deloitte.fms.model.User;
import com.deloitte.fms.service.AuthService;

@Service
public class AuthServiceImpl implements AuthService {
    private final UserDao userDao;

    public AuthServiceImpl(UserDao userDao) {
        this.userDao = userDao;
    }

    // Register new user account.
    @Override
    public SignupResponseDto signup(SignupRequestDto requestDto) {
        if (userDao.findByEmail(requestDto.getEmail()).isPresent()) {
            return new SignupResponseDto(false, "Email already exists. Please use another email.");
        }

        User user = new User();
        user.setEmail(requestDto.getEmail());
        user.setPassword(requestDto.getPassword());
        user.setRole(requestDto.getRole().toUpperCase(Locale.ROOT));

        int rows = userDao.save(user);
        if (rows > 0) {
            return new SignupResponseDto(true, "Signup successful. Account created.");
        }
        return new SignupResponseDto(false, "Signup failed. No data was saved.");
    }

    // Authenticate login credentials safely.
    @Override
    public LoginResponseDto login(LoginRequestDto requestDto) {
        User user = userDao.findByEmail(requestDto.getEmail()).orElse(null);
        if (user == null || !requestDto.getPassword().equals(user.getPassword())) {
            return new LoginResponseDto(false, 0L, null, null);
        }

        return new LoginResponseDto(true, user.getId(), user.getEmail(), user.getRole());
    }
}
