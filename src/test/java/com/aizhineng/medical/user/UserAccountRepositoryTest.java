package com.aizhineng.medical.user;

import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;

@DataJpaTest
class UserAccountRepositoryTest {

    @Autowired
    private UserAccountRepository userAccountRepository;

    @Test
    void findsUserByUsernameAndEmail() {
        UserAccount user = new UserAccount("alice", "alice@example.com", "encoded-password", Role.ROLE_USER);
        userAccountRepository.saveAndFlush(user);

        assertTrue(userAccountRepository.findByUsername("alice").isPresent());
        assertTrue(userAccountRepository.findByEmail("alice@example.com").isPresent());
    }
}
