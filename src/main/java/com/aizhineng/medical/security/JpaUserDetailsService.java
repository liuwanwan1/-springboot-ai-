package com.aizhineng.medical.security;

import com.aizhineng.medical.user.UserAccount;
import com.aizhineng.medical.user.UserAccountRepository;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class JpaUserDetailsService implements UserDetailsService {

    private final UserAccountRepository userAccountRepository;

    public JpaUserDetailsService(UserAccountRepository userAccountRepository) {
        this.userAccountRepository = userAccountRepository;
    }

    @Override
    @Transactional(readOnly = true)
    public UserDetails loadUserByUsername(String usernameOrEmail) {
        String principal = usernameOrEmail == null ? "" : usernameOrEmail.trim();
        String normalizedEmail = principal.toLowerCase();

        UserAccount user = userAccountRepository.findByUsername(principal)
                .or(() -> userAccountRepository.findByEmail(normalizedEmail))
                .orElseThrow(() -> new UsernameNotFoundException("User not found"));
        return user;
    }
}
