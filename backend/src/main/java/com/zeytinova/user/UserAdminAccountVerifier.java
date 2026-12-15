package com.zeytinova.user;

import com.zeytinova.security.AdminAccountVerifier;
import java.util.UUID;
import org.springframework.stereotype.Component;

@Component
class UserAdminAccountVerifier implements AdminAccountVerifier {

    private final UserRepository users;

    UserAdminAccountVerifier(UserRepository users) {
        this.users = users;
    }

    @Override
    public boolean isActiveAdmin(UUID userId) {
        return users.findById(userId).filter(user -> user.getRole() == Role.ADMIN && user.isEnabled()).isPresent();
    }
}
