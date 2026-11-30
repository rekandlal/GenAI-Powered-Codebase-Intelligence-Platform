
package com.codeintelligence.backend.security;

import org.springframework.security.oauth2.client.userinfo.DefaultOAuth2UserService;
import org.springframework.security.oauth2.client.userinfo.OAuth2UserRequest;
import org.springframework.security.oauth2.client.userinfo.OAuth2UserService;
import org.springframework.security.oauth2.core.OAuth2AuthenticationException;
import org.springframework.security.oauth2.core.user.OAuth2User;
import org.springframework.stereotype.Service;

import com.codeintelligence.backend.entity.User;
import com.codeintelligence.backend.services.UserService;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class GitHubOAuth2UserService
        implements OAuth2UserService<OAuth2UserRequest, OAuth2User> {

    private final UserService userService;

    private final DefaultOAuth2UserService delegate =
            new DefaultOAuth2UserService();

    @Override
    public OAuth2User loadUser(OAuth2UserRequest userRequest)
            throws OAuth2AuthenticationException {

        // Get user information from GitHub
        OAuth2User githubUser = delegate.loadUser(userRequest);

        // Get GitHub access token
        String accessToken =
                userRequest.getAccessToken().getTokenValue();

        // Get permissions granted by the user
        String scopes = String.join(
                ",",
                userRequest.getAccessToken().getScopes()
        );

        // Save or update user in database
        User user = userService.upsertFromGitHub(
                githubUser.getAttributes(),
                accessToken,
                scopes
        );

        // Return our custom logged-in user
        return new AppUserPrincipal(
                user,
                githubUser.getAttributes()
        );
    }
}
