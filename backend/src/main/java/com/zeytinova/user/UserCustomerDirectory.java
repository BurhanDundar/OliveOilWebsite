package com.zeytinova.user;

import com.zeytinova.order.CustomerDirectory;
import java.util.Collection;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import java.util.stream.Collectors;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Component;

@Component
class UserCustomerDirectory implements CustomerDirectory {

    private final UserRepository users;

    UserCustomerDirectory(UserRepository users) {
        this.users = users;
    }

    @Override
    public Map<UUID, Customer> describe(Collection<UUID> userIds) {
        return users.findAllById(userIds).stream()
                .collect(Collectors.toMap(User::getId, user -> new Customer(user.getId(), user.getEmail(), user.getFullName())));
    }

    @Override
    public Set<UUID> findIdsMatching(String query, int limit) {
        return users.findAll(UserSpecifications.matching(query, null, null), PageRequest.of(0, limit)).stream()
                .map(User::getId).collect(Collectors.toSet());
    }
}
