package com.ecommerce.security;

import org.springframework.security.authentication.AnonymousAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;

public final class UserContext {

    private UserContext() {
    }

    public static Long getCurrentUserId() {

        Long userId = getCurrentUserIdOrNull();

        if (userId == null) {
            throw new IllegalStateException(
                    "Authenticated user ID is not available"
            );
        }

        return userId;
    }

    public static Long getCurrentUserIdOrNull() {

        Authentication authentication =
                SecurityContextHolder.getContext().getAuthentication();

        // Anonymous or unauthenticated request
        if (authentication == null ||
                !authentication.isAuthenticated() ||
                authentication instanceof AnonymousAuthenticationToken) {

            return null;
        }

        if (!(authentication.getDetails() instanceof Long userId)) {
            throw new IllegalStateException(
                    "Authenticated user ID is not available"
            );
        }

        return userId;
    }
}