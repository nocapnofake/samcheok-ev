package com.samcheok.ev.domain;

import java.time.LocalDateTime;

public class User {
    private Long userId;
    private String username;
    private String passwordHash;
    private String fullName;
    private String role; // MEMBER, ADMIN
    private String teamPart;
    private LocalDateTime createdAt;

    public Long getUserId() { return userId; }
    public void setUserId(Long userId) { this.userId = userId; }
    public String getUsername() { return username; }
    public void setUsername(String username) { this.username = username; }
    public String getPasswordHash() { return passwordHash; }
    public void setPasswordHash(String passwordHash) { this.passwordHash = passwordHash; }
    public String getFullName() { return fullName; }
    public void setFullName(String fullName) { this.fullName = fullName; }
    public String getRole() { return role; }
    public void setRole(String role) { this.role = role; }
    public String getTeamPart() { return teamPart; }
    public void setTeamPart(String teamPart) { this.teamPart = teamPart; }
    public LocalDateTime getCreatedAt() { return createdAt; }
    public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }

    public boolean isAdmin() { return "ADMIN".equals(role); }
}
