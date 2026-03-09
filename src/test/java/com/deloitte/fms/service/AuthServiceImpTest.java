package com.deloitte.fms.service;

import com.deloitte.fms.dao.UserDao;
import com.deloitte.fms.dto.LoginRequestDto;
import com.deloitte.fms.dto.LoginResponseDto;
import com.deloitte.fms.dto.SignupRequestDto;
import com.deloitte.fms.dto.SignupResponseDto;
import com.deloitte.fms.model.User;
import com.deloitte.fms.service.impl.AuthServiceImpl;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.mockito.MockitoAnnotations;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;
@DisplayName("AuthServiceImpl Unit Tests")
public class AuthServiceImpTest {
    private UserDao userDao;
    private AuthService authService;

    @BeforeEach
    void setup() {
        MockitoAnnotations.openMocks(this);
        userDao = mock(UserDao.class);
        authService = new AuthServiceImpl(userDao);
    }
    @Test
    @DisplayName("Login- Success")
     void login_success() {
        User user = new User();
        user.setId(1L);
          user.setEmail("test@example.com");
        user.setPassword("password123");
        user.setRole("USER");

        when(userDao.findByEmail("test@example.com")).thenReturn(Optional.of(user));

        LoginRequestDto requestDto = new LoginRequestDto("test@example.com", "password123");
        LoginResponseDto response = authService.login(requestDto);

        assertTrue(response.isAuthenticated());
        assertEquals(1L, response.getUserId());
        assertEquals("test@example.com", response.getEmail());
        assertEquals("USER", response.getRole());
    }
    @Test
    @DisplayName("Login- Failure When user not found")
     void login_failure() {
        when(userDao.findByEmail("missing@example.com")).thenReturn(Optional.empty());
        LoginResponseDto response = authService.login(new LoginRequestDto("missing@example.com", "x"));
        assertFalse(response.isAuthenticated());
        assertEquals(0L, response.getUserId());
        assertNull(response.getEmail());
        assertNull(response.getRole());
    }
    @Test
    @DisplayName("Login- Failure When password is incorrect")
     void login_failure_incorrect_password() {
        User user = new User();
        user.setId(1L);
        user.setEmail("test@example.com");
        user.setPassword("password123");
        user.setRole("USER");

        when(userDao.findByEmail("test@example.com")).thenReturn(Optional.of(user));

        LoginRequestDto requestDto = new LoginRequestDto("test@example.com", "wrongpassword");
        LoginResponseDto response = authService.login(requestDto);

        assertFalse(response.isAuthenticated());
        assertEquals(0L, response.getUserId());
        assertNull(response.getEmail());
        assertNull(response.getRole());
    }
    @Test
    @DisplayName("Signup Failure when email already exists")
     void signup_failure_email_exists() {
        User existingUser = new User();
         existingUser.setEmail("test@example.com");
        when(userDao.findByEmail("test@example.com")).thenReturn(Optional.of(existingUser));
        
        SignupResponseDto res = authService.signup(new SignupRequestDto("test@example.com", "p123", "USER"));

        assertFalse(res.isSuccess());
        assertEquals("Email already exists. Please use another email.", res.getMessage());
        verify(userDao, never()).save(any(User.class));
    }
    @Test
    @DisplayName("Signup Success")
        void signup_success() {
            when(userDao.findByEmail("new@example.com")).thenReturn(Optional.empty());
            when(userDao.save(any(User.class))).thenReturn(1);

            SignupResponseDto res = authService.signup(new SignupRequestDto("new@example.com", "p123", "USER"));

            assertTrue(res.isSuccess());
                assertEquals("Signup successful. Account created.", res.getMessage());
            verify(userDao, times(1)).save(any(User.class));
    }
        @Test
    @DisplayName("Signup - fail when DAO save returns 0")
    void signup_saveFails() {
        when(userDao.findByEmail("new@example.com")).thenReturn(Optional.empty());
        when(userDao.save(any(User.class))).thenReturn(0);

        SignupResponseDto res = authService.signup(new SignupRequestDto("new@example.com", "p123", "USER"));

        assertFalse(res.isSuccess());
        assertEquals("Signup failed. No data was saved.", res.getMessage());
    }
}
