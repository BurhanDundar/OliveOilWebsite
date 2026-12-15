package com.zeytinova.user;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import java.time.Duration;
import java.time.Instant;
import java.util.UUID;

@Entity
@Table(name = "users")
public class User {

    static final int MAX_FAILED_ATTEMPTS = 5;
    static final Duration LOCK_DURATION = Duration.ofMinutes(15);

    @Id
    private UUID id;

    @Column(nullable = false, unique = true)
    private String email;

    @Column(name = "password_hash", nullable = false)
    private String passwordHash;

    @Column(name = "full_name", nullable = false)
    private String fullName;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private Role role;

    @Column(nullable = false)
    private boolean enabled = true;

    @Column(name = "failed_login_attempts", nullable = false)
    private int failedLoginAttempts;

    @Column(name = "locked_until")
    private Instant lockedUntil;

    @Column(name = "created_at", nullable = false)
    private Instant createdAt;

    protected User() {
        // JPA için
    }

    /** Yeni kayıtlar her zaman USER rolüyle başlar; e-posta küçük harfe çevrilerek saklanır. */
    public static User register(String email, String fullName, String passwordHash, Instant now) {
        User user = new User();
        user.id = UUID.randomUUID();
        user.email = email.strip().toLowerCase();
        user.fullName = fullName.strip();
        user.passwordHash = passwordHash;
        user.role = Role.USER;
        user.createdAt = now;
        return user;
    }

    /** Yönetici hesabı: yalnızca sunucu tarafı başlatma (bootstrap) tarafından oluşturulur, herkese açık uç nokta yoktur. */
    public static User createAdmin(String email, String fullName, String passwordHash, Instant now) {
        User user = register(email, fullName, passwordHash, now);
        user.role = Role.ADMIN;
        return user;
    }

    public void changeRole(Role newRole) {
        this.role = newRole;
    }

    public void enable() {
        this.enabled = true;
    }

    public void disable() {
        this.enabled = false;
    }

    public boolean isLocked(Instant now) {
        return lockedUntil != null && lockedUntil.isAfter(now);
    }

    /** Art arda hatalı girişte hesap geçici olarak kilitlenir (kaba kuvvet saldırılarına karşı). */
    public void recordFailedLogin(Instant now) {
        failedLoginAttempts++;
        if (failedLoginAttempts >= MAX_FAILED_ATTEMPTS) {
            lockedUntil = now.plus(LOCK_DURATION);
            failedLoginAttempts = 0;
        }
    }

    public void recordSuccessfulLogin() {
        failedLoginAttempts = 0;
        lockedUntil = null;
    }

    public UUID getId() { return id; }
    public String getEmail() { return email; }
    public String getPasswordHash() { return passwordHash; }
    public String getFullName() { return fullName; }
    public Role getRole() { return role; }
    public boolean isEnabled() { return enabled; }
    public Instant getLockedUntil() { return lockedUntil; }
    public Instant getCreatedAt() { return createdAt; }
}
