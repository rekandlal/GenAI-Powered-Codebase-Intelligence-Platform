package com.codeintelligence.backend.services;

import java.util.Map;
import java.util.UUID;

import org.springframework.security.crypto.encrypt.TextEncryptor;
import org.springframework.stereotype.Service;

import com.codeintelligence.backend.entity.User;
import com.codeintelligence.backend.repository.UserRepository;

import org.springframework.transaction.annotation.Transactional;
import lombok.RequiredArgsConstructor;

@Service 
@RequiredArgsConstructor  
public class UserService {

    private final UserRepository userRepository;
    private final TextEncryptor tokenEncryptor;



    @Transactional
    public User upsertFromGitHub(
            Map<String, Object> attributes,
            String accessToken,
            String scopes) {

        // Get GitHub user details
        Long githubId = toLong(attributes.get("id"));

        String login = String.valueOf(attributes.get("login"));

        String name = attributes.get("name") != null
                ? String.valueOf(attributes.get("name"))
                : login;

        String avatarUrl = attributes.get("avatar_url") != null
                ? String.valueOf(attributes.get("avatar_url"))
                : null;

        // Encrypt GitHub access token
        String encryptedToken = tokenEncryptor.encrypt(accessToken);

        // Find existing user or create new user
        User user = userRepository.findByGithubId(githubId)
                .orElseGet(User::new);

        // Set user details
        user.setGithubId(githubId);
        user.setGithubUsername(login);
        user.setDisplayName(name);
        user.setAvatarUrl(avatarUrl);
        user.setAccessToken(encryptedToken);
        user.setTokenScopes(scopes);

        // Save user in database
        return userRepository.save(user);
    }



    @Transactional(readOnly = true)
    public User requiredById(UUID id){
        return userRepository.findById(id).orElseThrow(() -> new IllegalArgumentException("User not found"));
    }
    
    public String decryptAccessToken(User user){
        return tokenEncryptor.decrypt(user.getAccessToken());
    }

    private static Long toLong(Object value) {
    if (value == null) {
        return null;
    }

    if (value instanceof Number number) {
        return number.longValue();
    }

    return Long.parseLong(String.valueOf(value));
}
}
