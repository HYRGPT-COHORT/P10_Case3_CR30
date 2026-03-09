package com.deloitte.fms.dto;

public class LoginResponseDto {
    private boolean authenticated;
    private long userId;
    private String email;
    private String role;

    public LoginResponseDto() {
    }

    public LoginResponseDto(boolean authenticated, long userId, String email, String role) {
        this.authenticated = authenticated;
        this.userId = userId;
        this.email = email;
        this.role = role;
    }

    public boolean isAuthenticated() {
        return authenticated;
    }

    public void setAuthenticated(boolean authenticated) {
        this.authenticated = authenticated;
    }

    public long getUserId() {
        return userId;
    }

    public void setUserId(long userId) {
        this.userId = userId;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public String getRole() {
        return role;
    }

    public void setRole(String role) {
        this.role = role;
    }
}
