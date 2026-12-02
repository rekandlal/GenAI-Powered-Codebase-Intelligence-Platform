package com.codeintelligence.backend.dto;

import java.time.Instant;
import java.util.UUID;

import com.codeintelligence.backend.entity.IndexStatus;

public record IndexStatusResponse(
        UUID repositoryId,
        IndexStatus indexStatus,
        int filesTotal,
        int filesProcessed,
        int chunkCount,
        Instant indexedAt,
        String errorMessage) {
}