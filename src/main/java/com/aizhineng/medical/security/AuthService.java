package com.aizhineng.medical.security;

import com.aizhineng.medical.security.dto.AuthResponse;
import com.aizhineng.medical.security.dto.LoginRequest;
import com.aizhineng.medical.security.dto.RegisterRequest;
import com.aizhineng.medical.security.dto.UserSummary;
import com.aizhineng.medical.user.Role;
import com.aizhineng.medical.user.UserAccount;
import com.aizhineng.medical.user.UserAccountRepository;
import java.util.Locale;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class AuthService {

    private static final int MIN_PASSWORD_LENGTH = 8;

    private final UserAccountRepository userAccountRepository;
    private final PasswordEncoder passwordEncoder;
    private final AuthenticationManager authenticationManager;
    private final UserDetailsService userDetailsService;
    private final JwtTokenProvider jwtTokenProvider;

    public AuthService(
            UserAccountRepository userAccountRepository,
            PasswordEncoder passwordEncoder,
            AuthenticationManager authenticationManager,
            UserDetailsService userDetailsService,
            JwtTokenProvider jwtTokenProvider) {
        this.userAccountRepository = userAccountRepository;
        this.passwordEncoder = passwordEncoder;
        this.authenticationManager = authenticationManager;
        this.userDetailsService = userDetailsService;
        this.jwtTokenProvider = jwtTokenProvider;
    }

    @Transactional
    public AuthResponse register(RegisterRequest request) {
        if (request == null) {
            throw new IllegalArgumentException("Request body is required");
        }
        String username = normalizeUsername(request.getUsername());
        String email = normalizeEmail(request.getEmail());
        String password = requirePassword(request.getPassword());

        if (userAccountRepository.existsByUsername(username)) {
            throw new IllegalArgumentException("Username is already registered");
        }
        if (userAccountRepository.existsByEmail(email)) {
            throw new IllegalArgumentException("Email is already registered");
        }

        UserAccount user = new UserAccount(username, email, passwordEncoder.encode(password), Role.ROLE_USER);
        UserAccount savedUser = userAccountRepository.save(user);
        return buildAuthResponse(savedUser);
    }

    @Transactional(readOnly = true)
    public AuthResponse login(LoginRequest request) {
        if (request == null) {
            throw new IllegalArgumentException("Request body is required");
        }
        String usernameOrEmail = requireText(request.getUsernameOrEmail(), "Username or email is required");
        String password = requireText(request.getPassword(), "Password is required");

        Authentication authentication = authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(usernameOrEmail.trim(), password));

        Object principal = authentication.getPrincipal();
        if (principal instanceof UserAccount user) {
            return buildAuthResponse(user);
        }
        if (principal instanceof UserDetails userDetails) {
            UserAccount user = (UserAccount) userDetailsService.loadUserByUsername(userDetails.getUsername());
            return buildAuthResponse(user);
        }

        UserAccount user = (UserAccount) userDetailsService.loadUserByUsername(usernameOrEmail.trim());
        return buildAuthResponse(user);
    }

    private AuthResponse buildAuthResponse(UserAccount user) {
        String token = jwtTokenProvider.createToken(user);
        return AuthResponse.bearer(token, jwtTokenProvider.getExpiresInSeconds(), UserSummary.from(user));
    }

    private String normalizeUsername(String username) {
        String normalized = requireText(username, "Username is required").trim();
        if (normalized.length() < 3 || normalized.length() > 64) {
            throw new IllegalArgumentException("Username must be between 3 and 64 characters");
        }
        return normalized;
    }

    private String normalizeEmail(String email) {
        String normalized = requireText(email, "Email is required").trim().toLowerCase(Locale.ROOT);
        if (normalized.length() > 128 || !normalized.contains("@")) {
            throw new IllegalArgumentException("Email is invalid");
        }
        return normalized;
    }

    private String requirePassword(String password) {
        String normalized = requireText(password, "Password is required");
        if (normalized.length() < MIN_PASSWORD_LENGTH) {
            throw new IllegalArgumentException("Password must be at least 8 characters");
        }
        return normalized;
    }

    private String requireText(String value, String message) {
        if (value == null || value.isBlank()) {
            throw new IllegalArgumentException(message);
        }
        return value;
    }
}
