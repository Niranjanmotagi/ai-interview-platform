package com.aimock.interview.user.mapper;

import com.aimock.interview.user.domain.Role;
import com.aimock.interview.user.domain.User;
import com.aimock.interview.user.dto.UserResponse;
import org.springframework.stereotype.Component;

import java.util.Set;
import java.util.TreeSet;
import java.util.stream.Collectors;

/**
 * Maps {@link User} entities to API DTOs. Must be invoked inside a transaction
 * because it touches the lazily-loaded roles collection.
 */
@Component
public class UserMapper {

    public UserResponse toResponse(User user) {
        Set<String> roleNames = user.getRoles().stream()
                .map(Role::getName)
                .collect(Collectors.toCollection(TreeSet::new));

        return new UserResponse(
                user.getId(),
                user.getFullName(),
                user.getEmail(),
                roleNames,
                user.isEnabled(),
                user.getCreatedAt()
        );
    }
}
