package com.coherentsolutions.springaiopenaibasics.raw;

import com.coherentsolutions.springaiopenaibasics.raw.models.OpenAIResponse;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.test.context.SpringBootTest;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * Basic test for RawOpenAIApiDemo to verify it works independently.
 *
 * This test verifies that the raw HTTP implementation can:
 * 1. Build proper JSON requests
 * 2. Send HTTP requests with correct headers
 * 3. Parse JSON responses
 * 4. Extract the answer text
 */
@SpringBootTest
class RawOpenAIApiDemoTest {

    private RawOpenAIApiDemo rawApiClient;

    @Value("${spring.ai.openai.api-key}")
    private String apiKey;

    @BeforeEach
    void setUp() {
        rawApiClient = new RawOpenAIApiDemo(apiKey);
    }

    @Test
    void testBasicQuestionAnswering() throws Exception {
        // Given a simple question
        String question = "What is 2+2? Answer with just the number.";

        // When we get an answer
        String answer = rawApiClient.getAnswer(question);

        // Then we should get a valid response
        assertThat(answer).isNotBlank();
        System.out.println("Question: " + question);
        System.out.println("Answer: " + answer);
    }

    @Test
    void testDetailedResponse() throws Exception {
        // Given a question
        String question = "Say 'Hello'";

        // When we get detailed response
        OpenAIResponse response = rawApiClient.getDetailedResponse(question);

        // Then we should get all response metadata
        assertThat(response).isNotNull();
        assertThat(response.getId()).isNotBlank();
        assertThat(response.getModel()).isNotBlank();
        assertThat(response.getAnswerText()).isNotBlank();
        assertThat(response.getUsage()).isNotNull();
        assertThat(response.getUsage().getTotalTokens()).isGreaterThan(0);

        System.out.println("\n=== Detailed Response Test ===");
        System.out.println("Response ID: " + response.getId());
        System.out.println("Model: " + response.getModel());
        System.out.println("Answer: " + response.getAnswerText());
        System.out.println("Prompt tokens: " + response.getUsage().getPromptTokens());
        System.out.println("Completion tokens: " + response.getUsage().getCompletionTokens());
        System.out.println("Total tokens: " + response.getUsage().getTotalTokens());
    }
}
