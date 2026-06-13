package com.aizhineng.medical.security.dto;

import com.aizhineng.medical.user.Role;
import com.aizhineng.medical.user.UserAccount;

public record UserSummary(Long id, String username, String email, Role role) {

    public static UserSummary from(UserAccount user) {
        return new UserSummary(user.getId(), user.getUsername(), user.getEmail(), user.getRole());
    }
}
