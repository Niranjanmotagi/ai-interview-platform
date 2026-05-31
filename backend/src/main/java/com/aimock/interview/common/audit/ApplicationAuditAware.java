package com.aimock.interview.common.audit;

import org.springframework.data.domain.AuditorAware;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;

import java.util.Optional;

/**
 * Supplies the current principal for JPA's {@code @CreatedBy}/{@code @LastModifiedBy}.
 * Falls back to {@code "system"} for unauthenticated contexts (bootstrap, schedulers).
 */
public class ApplicationAuditAware implements AuditorAware<String> {

    private static final String SYSTEM = "system";

    @Override
    public Optional<String> getCurrentAuditor() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        if (authentication == null
                || !authentication.isAuthenticated()
                || "anonymousUser".equals(String.valueOf(authentication.getPrincipal()))) {
            return Optional.of(SYSTEM);
        }
        return Optional.ofNullable(authentication.getName()).or(() -> Optional.of(SYSTEM));
    }
}
