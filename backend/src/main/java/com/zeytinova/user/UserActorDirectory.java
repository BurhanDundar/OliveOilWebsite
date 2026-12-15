package com.zeytinova.user;

import com.zeytinova.audit.ActorDirectory;
import java.util.UUID;
import org.springframework.stereotype.Component;

@Component
class UserActorDirectory implements ActorDirectory {

    private final UserRepository users;

    UserActorDirectory(UserRepository users) {
        this.users = users;
    }

    @Override
    public String emailOf(UUID userId) {
        return users.findById(userId).map(User::getEmail).orElse("(bilinmiyor)");
    }
}
