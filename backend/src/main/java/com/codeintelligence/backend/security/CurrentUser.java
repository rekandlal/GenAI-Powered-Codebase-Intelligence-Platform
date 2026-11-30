
package com.codeintelligence.backend.security;

import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;

import com.codeintelligence.backend.exceptions.UnauthorizedException;

@Component
public class CurrentUser {

    public AppUserPrincipal require() {

        // fetching user that are currently login in github, so we know which user is logged in on github
        Authentication auth =
                SecurityContextHolder.getContext().getAuthentication();

        if (auth == null ||
                !(auth.getPrincipal() instanceof AppUserPrincipal principal)) {

            throw new UnauthorizedException("Not authenticated");
        }

        return principal;
    }
}
