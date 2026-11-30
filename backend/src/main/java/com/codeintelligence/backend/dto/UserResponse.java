package com.codeintelligence.backend.dto;

import java.util.UUID;

public record UserResponse(UUID id,
    Long githubId,
    String githubUsername,
    String displayName,
    String avatarUrl) {

}


// Notes: new concept (about records)

/* When we use a normal class for a DTO, we have to write a lot of code, like constructors, getter methods, equals(), hashCode(), and toString(). Instead of writing all these things manually, we can use a record. A record is a special type of class in Java used to store data. It automatically generates the constructor, accessor methods, equals(), hashCode(), and toString() methods. That's why records are commonly used for DTOs because they reduce boilerplate code. */
