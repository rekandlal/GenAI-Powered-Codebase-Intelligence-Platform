package com.codeintelligence.backend.services.ai;

import java.util.List;

import com.codeintelligence.backend.dto.CitationDto;

public record RetrievedContext(
        List<CitationDto> citations,
        String contextText) {
}