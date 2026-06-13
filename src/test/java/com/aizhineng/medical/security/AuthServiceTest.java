package com.aizhineng.medical.security;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.aizhineng.medical.security.dto.AuthResponse;
import com.aizhineng.medical.security.dto.LoginRequest;
import com.aizhineng.medical.security.dto.RegisterRequest;
import com.aizhineng.medical.user.Role;
import com.aizhineng.medical.user.UserAccount;
import com.aizhineng.medical.user.UserAccountRepository;
import java.time.Duration;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.crypto.password.PasswordEncoder;

@ExtendWith(MockitoExtension.class)
class AuthServiceTest {

    @Mock
    private UserAccountRepository userAccountRepository;

    @Mock
    private PasswordEncoder passwordEncoder;

    @Mock
    private AuthenticationManager authenticationManager;

    @Mock
    private UserDetailsService userDetailsService;

    private AuthService authService;

    @BeforeEach
    void setUp() {
        JwtTokenProvider jwtTokenProvider = new JwtTokenProvider(
                "unit-test-secret-with-enough-entropy",
                Duration.ofHours(1));
        authService = new AuthService(
                userAccountRepository,
                passwordEncoder,
                authenticationManager,
                userDetailsService,
                jwtTokenProvider);
    }

    @Test
    void registersUserWithEncodedPasswordAndNormalizedEmail() {
        RegisterRequest request = new RegisterRequest("alice", "ALICE@EXAMPLE.COM", "strong-pass");
        when(userAccountRepository.existsByUsername("alice")).thenReturn(false);
        when(userAccountRepository.existsByEmail("alice@example.com")).thenReturn(false);
        when(passwordEncoder.encode("strong-pass")).thenReturn("encoded-password");
        when(userAccountRepository.save(any(UserAccount.class))).thenAnswer(invocation -> invocation.getArgument(0));

        AuthResponse response = authService.register(request);

        assertNotNull(response.token());
        assertEquals("Bearer", response.tokenType());
        assertEquals("alice", response.user().username());
        assertEquals("alice@example.com", response.user().email());
        assertEquals(Role.ROLE_USER, response.user().role());
        verify(passwordEncoder).encode("strong-pass");
    }

    @Test
    void rejectsDuplicateUsername() {
        RegisterRequest request = new RegisterRequest("alice", "alice@example.com", "strong-pass");
        when(userAccountRepository.existsByUsername("alice")).thenReturn(true);

        assertThrows(IllegalArgumentException.class, () -> authService.register(request));
    }

    @Test
    void logsInAuthenticatedUser() {
        UserAccount user = new UserAccount("alice", "alice@example.com", "encoded-password", Role.ROLE_USER);
        UsernamePasswordAuthenticationToken authentication = new UsernamePasswordAuthenticationToken(
                user,
                null,
                user.getAuthorities());
        when(authenticationManager.authenticate(any(UsernamePasswordAuthenticationToken.class)))
                .thenReturn(authentication);

        AuthResponse response = authService.login(new LoginRequest("alice", "strong-pass"));

        assertNotNull(response.token());
        assertEquals("alice", response.user().username());
        verify(authenticationManager).authenticate(any(UsernamePasswordAuthenticationToken.class));
    }
}
