package com.codeintelligence.backend.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.crypto.encrypt.Encryptors;
import org.springframework.security.crypto.encrypt.TextEncryptor;

@Configuration 
public class EncryptionConfig {
    
    @Bean
    public TextEncryptor textEncryptor() {
        return Encryptors.delux(
            "my-secret-password",
            "0123456789abcdef"
        );
    }
    
}
