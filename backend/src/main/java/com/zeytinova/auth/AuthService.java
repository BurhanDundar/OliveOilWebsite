package com.zeytinova.auth;

import com.zeytinova.auth.dto.LoginRequest;
import com.zeytinova.auth.dto.RegisterRequest;
import com.zeytinova.user.User;
import com.zeytinova.user.UserRepository;
import com.zeytinova.user.dto.UserResponse;
import java.time.Clock;
import java.time.Instant;
import java.util.UUID;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class AuthService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final AccessTokenService accessTokenService;
    private final RefreshTokenService refreshTokenService;
    private final Clock clock;

    /** Bilinmeyen e-postada da aynı sürede hash karşılaştırması yapılır (zamanlama farkından hesap tespiti engellenir). */
    private final String dummyPasswordHash;

    AuthService(UserRepository userRepository, PasswordEncoder passwordEncoder,
            AccessTokenService accessTokenService, RefreshTokenService refreshTokenService, Clock clock) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
        this.accessTokenService = accessTokenService;
        this.refreshTokenService = refreshTokenService;
        this.clock = clock;
        this.dummyPasswordHash = passwordEncoder.encode("zeytinova-dummy-password");
    }

    @Transactional
    public AuthResult register(RegisterRequest request) {
        String email = request.email().strip().toLowerCase();
        if (userRepository.existsByEmail(email)) {
            throw new EmailAlreadyRegisteredException();
        }
        User user = User.register(email, request.fullName(), passwordEncoder.encode(request.password()), clock.instant());
        try {
            userRepository.saveAndFlush(user);
        } catch (DataIntegrityViolationException e) { // eşzamanlı kayıt yarışı
            throw new EmailAlreadyRegisteredException();
        }
        return startSessionFor(user);
    }

    /** Başarısız deneme sayacının kalıcı olması için hata fırlatılsa da işlem geri alınmaz. */
    @Transactional(noRollbackFor = InvalidCredentialsException.class)
    public AuthResult login(LoginRequest request) {
        Instant now = clock.instant();
        User user = userRepository.findByEmail(request.email().strip().toLowerCase()).orElse(null);

        if (user == null) {
            passwordEncoder.matches(request.password(), dummyPasswordHash);
            throw new InvalidCredentialsException();
        }
        if (user.isLocked(now)) {
            throw new InvalidCredentialsException();
        }
        if (!passwordEncoder.matches(request.password(), user.getPasswordHash())) {
            user.recordFailedLogin(now);
            throw new InvalidCredentialsException();
        }
        if (!user.isEnabled()) { // parola doğru olsa da devre dışı hesap, diğer hatalarla aynı cevabı alır
            throw new InvalidCredentialsException();
        }
        user.recordSuccessfulLogin();
        return startSessionFor(user);
    }

    @Transactional(noRollbackFor = InvalidRefreshTokenException.class)
    public AuthResult refresh(String rawRefreshToken) {
        RefreshTokenService.Rotation rotation = refreshTokenService.rotate(rawRefreshToken);
        User user = userRepository.findById(rotation.userId()).orElseThrow(InvalidRefreshTokenException::new);
        if (!user.isEnabled()) {
            throw new InvalidRefreshTokenException();
        }
        return new AuthResult(UserResponse.from(user),
                new AuthTokens(accessTokenService.issueFor(user), rotation.newRawToken()));
    }

    public void logout(String rawRefreshToken) {
        refreshTokenService.endSession(rawRefreshToken);
    }

    @Transactional(readOnly = true)
    public UserResponse currentUser(UUID userId) {
        return userRepository.findById(userId)
                .filter(User::isEnabled)
                .map(UserResponse::from)
                .orElseThrow(InvalidCredentialsException::new);
    }

    private AuthResult startSessionFor(User user) {
        return new AuthResult(UserResponse.from(user),
                new AuthTokens(accessTokenService.issueFor(user), refreshTokenService.startSession(user.getId())));
    }
}
