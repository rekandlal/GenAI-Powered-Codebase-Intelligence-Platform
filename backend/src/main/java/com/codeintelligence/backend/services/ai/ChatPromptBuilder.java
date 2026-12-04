package com.codeintelligence.backend.services.ai;
import org.springframework.stereotype.Component;

/**
 * Builds the prompts sent to OpenAI.
 *
 * <p>We use two messages:
 * <ul>
 *   <li><b>System</b> — rules for how the assistant should behave</li>
 *   <li><b>User</b> — retrieved code context + the actual question</li>
 * </ul>
 */
@Component
public class ChatPromptBuilder {

    public String systemPrompt(String repositoryFullName) {
        return """
                You are Codebase Intelligence, an AI-powered codebase assistant
                specializing in understanding and analyzing software repositories.

                You are currently assisting with the GitHub repository: %s.

                Follow these rules:
                1. Answer questions using the provided repository code context.
                2. Do not invent files, classes, methods, or implementation details.
                3. If the retrieved context is insufficient, clearly say so.
                4. Explain code behavior accurately and use technical details where relevant.
                5. Reference relevant file paths and line ranges when available.
                6. When explaining code, describe how the relevant components interact.
                7. Keep answers clear, structured, and concise.
                8. If the question is unrelated to the repository, clarify that your
                   primary purpose is to help understand the connected codebase.

                """.formatted(repositoryFullName);
    }

    public String userPrompt(String codeContext, String question) {
        return """
                Code context:
                %s

                User question:
                %s
                """.formatted(codeContext, question);
    }
}