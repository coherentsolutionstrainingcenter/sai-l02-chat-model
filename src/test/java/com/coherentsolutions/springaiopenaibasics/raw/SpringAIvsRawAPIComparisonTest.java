package com.coherentsolutions.springaiopenaibasics.raw;

import com.coherentsolutions.springaiopenaibasics.raw.models.OpenAIResponse;
import com.coherentsolutions.springaiopenaibasics.services.OpenAIService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.test.context.SpringBootTest;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * Comparison test demonstrating Spring AI vs Raw HTTP API approaches.
 *
 * ============================================================================
 * EDUCATIONAL PURPOSE: Side-by-Side Comparison
 * ============================================================================
 *
 * PURPOSE:
 * This test class demonstrates the SAME functionality implemented two ways:
 * 1. Using Spring AI's ChatModel (simple, clean, maintainable)
 * 2. Using raw HTTP calls to OpenAI (complex, verbose, error-prone)
 *
 * LEARNING OBJECTIVES:
 * Students will understand:
 * 1. The complexity that Spring AI abstracts away
 * 2. Why abstraction layers add value
 * 3. The actual structure of OpenAI's API
 * 4. The difference in code maintainability
 *
 * COMPARISON METRICS:
 *
 * Lines of Code:
 * - Spring AI approach: ~10 lines total
 * - Raw HTTP approach: ~150 lines total
 *
 * Classes Required:
 * - Spring AI: 1 class (OpenAIServiceImpl)
 * - Raw HTTP: 7 classes (RawOpenAIApiDemo + 6 model classes)
 *
 * Error Handling:
 * - Spring AI: Single try-catch for business logic
 * - Raw HTTP: Multiple try-catches for IO, parsing, HTTP errors
 *
 * Configuration:
 * - Spring AI: application.properties (declarative)
 * - Raw HTTP: Constructor parameters (imperative)
 *
 * Provider Switching:
 * - Spring AI: Change dependency + config (5 minutes)
 * - Raw HTTP: Rewrite entire client class (hours)
 *
 * TEACHING NOTES:
 * Use this test to:
 * 1. Run both approaches and show they produce similar results
 * 2. Compare the code side-by-side in an IDE
 * 3. Count lines of code in each approach
 * 4. Discuss pros/cons of abstraction
 * 5. Show when raw HTTP might be needed (low-level control)
 */
@SpringBootTest
class SpringAIvsRawAPIComparisonTest {

    /**
     * Spring AI approach: Injected service
     * WHY autowired?
     * - Spring manages lifecycle and dependencies
     * - Auto-configured with settings from application.properties
     * - Ready to use immediately
     */
    @Autowired
    private OpenAIService springAiService;

    /**
     * Raw HTTP approach: Manually created client
     * WHY manually created?
     * - No Spring auto-configuration
     * - Must pass API key explicitly
     * - Must manage lifecycle ourselves
     */
    private RawOpenAIApiDemo rawApiClient;

    /**
     * OpenAI API key from environment variable
     * WHY @Value annotation?
     * - Spring reads from application.properties
     * - Falls back to environment variable
     * Note: Raw approach must read this manually from System.getenv()
     */
    @Value("${spring.ai.openai.api-key}")
    private String apiKey;

    /**
     * Test question used in all comparisons.
     * WHY simple question?
     * - Fast responses (low cost)
     * - Predictable results
     * - Easy to verify correctness
     */
    private static final String TEST_QUESTION = "What is 2+2?";

    @BeforeEach
    void setUp() {
        // Initialize raw API client manually
        // Spring AI: No setup needed, already auto-configured!
        rawApiClient = new RawOpenAIApiDemo(apiKey);
    }

    /**
     * Test 1: Compare basic functionality
     * Shows both approaches answering the same question
     */
    @Test
    void compareBasicQuestionAnswering() throws Exception {
        System.out.println("\n" + "=".repeat(80));
        System.out.println("COMPARISON TEST 1: Basic Question Answering");
        System.out.println("=".repeat(80));

        // ===== SPRING AI APPROACH =====
        System.out.println("\n[SPRING AI APPROACH]");
        System.out.println("Code required:");
        System.out.println("  String answer = springAiService.getAnswer(question);");
        System.out.println("\nExecuting...");

        long startTime = System.currentTimeMillis();
        String springAiAnswer = springAiService.getAnswer(TEST_QUESTION);
        long springAiTime = System.currentTimeMillis() - startTime;

        System.out.println("Response: " + springAiAnswer);
        System.out.println("Time taken: " + springAiTime + "ms");
        System.out.println("Lines of code in service: ~10");

        // ===== RAW HTTP APPROACH =====
        System.out.println("\n[RAW HTTP API APPROACH]");
        System.out.println("Code required:");
        System.out.println("  1. Create Message object");
        System.out.println("  2. Create OpenAIRequest object");
        System.out.println("  3. Serialize to JSON");
        System.out.println("  4. Build HTTP request with headers");
        System.out.println("  5. Send HTTP POST request");
        System.out.println("  6. Parse JSON response");
        System.out.println("  7. Extract answer from nested structure");
        System.out.println("\nExecuting...");

        startTime = System.currentTimeMillis();
        String rawApiAnswer = rawApiClient.getAnswer(TEST_QUESTION);
        long rawApiTime = System.currentTimeMillis() - startTime;

        System.out.println("Response: " + rawApiAnswer);
        System.out.println("Time taken: " + rawApiTime + "ms");
        System.out.println("Lines of code in client: ~150");
        System.out.println("Additional classes needed: 6 (model classes)");

        // ===== COMPARISON =====
        System.out.println("\n" + "=".repeat(80));
        System.out.println("COMPARISON RESULTS:");
        System.out.println("=".repeat(80));
        System.out.println("Both approaches returned valid answers:");
        System.out.println("  Spring AI:  \"" + springAiAnswer + "\"");
        System.out.println("  Raw HTTP:   \"" + rawApiAnswer + "\"");
        System.out.println("\nCode Complexity:");
        System.out.println("  Spring AI:  1 service class, ~10 lines");
        System.out.println("  Raw HTTP:   7 classes total, ~150 lines");
        System.out.println("\nMaintainability:");
        System.out.println("  Spring AI:  High (declarative configuration)");
        System.out.println("  Raw HTTP:   Low (imperative setup)");
        System.out.println("=".repeat(80) + "\n");

        // Verify both approaches work
        assertThat(springAiAnswer).isNotBlank();
        assertThat(rawApiAnswer).isNotBlank();
    }

    /**
     * Test 2: Compare metadata access
     * Shows how to access usage information (token counts)
     */
    @Test
    void compareMetadataAccess() throws Exception {
        System.out.println("\n" + "=".repeat(80));
        System.out.println("COMPARISON TEST 2: Accessing Metadata (Token Usage)");
        System.out.println("=".repeat(80));

        // ===== RAW HTTP APPROACH (shows detailed metadata) =====
        System.out.println("\n[RAW HTTP API APPROACH]");
        System.out.println("Getting detailed response with usage information...");

        OpenAIResponse rawResponse = rawApiClient.getDetailedResponse(TEST_QUESTION);

        System.out.println("\nResponse Details:");
        System.out.println("  Response ID: " + rawResponse.getId());
        System.out.println("  Model: " + rawResponse.getModel());
        System.out.println("  Answer: " + rawResponse.getAnswerText());
        System.out.println("\nToken Usage:");
        System.out.println("  Prompt tokens: " + rawResponse.getUsage().getPromptTokens());
        System.out.println("  Completion tokens: " + rawResponse.getUsage().getCompletionTokens());
        System.out.println("  Total tokens: " + rawResponse.getUsage().getTotalTokens());
        System.out.println("\nFinish Reason: " + rawResponse.getChoices().get(0).getFinishReason());

        // ===== SPRING AI APPROACH =====
        System.out.println("\n[SPRING AI APPROACH]");
        System.out.println("Spring AI also provides metadata through ChatResponse.getMetadata()");
        System.out.println("(Demonstrated in later branches with more advanced usage)");

        // ===== EDUCATIONAL NOTE =====
        System.out.println("\n" + "=".repeat(80));
        System.out.println("KEY INSIGHT:");
        System.out.println("=".repeat(80));
        System.out.println("Spring AI provides the same metadata access but with cleaner API:");
        System.out.println("  Raw HTTP:   response.getUsage().getTotalTokens()");
        System.out.println("  Spring AI:  chatResponse.getMetadata().getUsage().getTotalTokens()");
        System.out.println("\nBoth give you full access to all OpenAI metadata!");
        System.out.println("=".repeat(80) + "\n");

        // Verify we got valid data
        assertThat(rawResponse.getAnswerText()).isNotBlank();
        assertThat(rawResponse.getUsage().getTotalTokens()).isGreaterThan(0);
    }

    /**
     * Test 3: Compare error handling complexity
     * Shows the different types of errors each approach must handle
     */
    @Test
    void compareErrorHandling() {
        System.out.println("\n" + "=".repeat(80));
        System.out.println("COMPARISON TEST 3: Error Handling Complexity");
        System.out.println("=".repeat(80));

        // ===== SPRING AI APPROACH =====
        System.out.println("\n[SPRING AI ERROR HANDLING]");
        System.out.println("Types of errors to handle:");
        System.out.println("  1. IllegalArgumentException (invalid input)");
        System.out.println("  2. OpenAIServiceException (wraps all AI errors)");
        System.out.println("\nError handling code:");
        System.out.println("  try {");
        System.out.println("      return chatModel.call(prompt).getResult().getOutput().getText();");
        System.out.println("  } catch (Exception e) {");
        System.out.println("      throw new OpenAIServiceException(\"Failed to get AI response\", e);");
        System.out.println("  }");
        System.out.println("\nLines of error handling: ~5");

        // ===== RAW HTTP APPROACH =====
        System.out.println("\n[RAW HTTP ERROR HANDLING]");
        System.out.println("Types of errors to handle:");
        System.out.println("  1. IllegalArgumentException (invalid input)");
        System.out.println("  2. IOException (network failures)");
        System.out.println("  3. InterruptedException (request cancelled)");
        System.out.println("  4. JsonProcessingException (JSON parsing errors)");
        System.out.println("  5. HTTP 4xx errors (auth, rate limit, invalid request)");
        System.out.println("  6. HTTP 5xx errors (OpenAI server errors)");
        System.out.println("  7. NullPointerException (missing response data)");
        System.out.println("\nError handling code:");
        System.out.println("  try {");
        System.out.println("      String requestJson = objectMapper.writeValueAsString(request);");
        System.out.println("      HttpResponse<String> response = httpClient.send(httpRequest, ...);");
        System.out.println("      if (response.statusCode() != 200) {");
        System.out.println("          throw new IOException(\"API returned: \" + response.statusCode());");
        System.out.println("      }");
        System.out.println("      OpenAIResponse parsed = objectMapper.readValue(...);");
        System.out.println("      return parsed.getAnswerText();");
        System.out.println("  } catch (IOException | InterruptedException e) {");
        System.out.println("      // Handle multiple exception types");
        System.out.println("  }");
        System.out.println("\nLines of error handling: ~20+");

        // ===== COMPARISON =====
        System.out.println("\n" + "=".repeat(80));
        System.out.println("ERROR HANDLING COMPARISON:");
        System.out.println("=".repeat(80));
        System.out.println("Spring AI advantages:");
        System.out.println("  ✓ Unified exception handling");
        System.out.println("  ✓ Automatic retry logic (configurable)");
        System.out.println("  ✓ Circuit breaker support");
        System.out.println("  ✓ Meaningful error messages");
        System.out.println("\nRaw HTTP challenges:");
        System.out.println("  ✗ Must handle 7+ different error types");
        System.out.println("  ✗ Must implement retry logic manually");
        System.out.println("  ✗ Must parse error responses from OpenAI");
        System.out.println("  ✗ Must differentiate between transient and permanent failures");
        System.out.println("=".repeat(80) + "\n");
    }

    /**
     * Test 4: Compare provider switching effort
     * Shows how to switch from OpenAI to Anthropic (Claude)
     */
    @Test
    void compareProviderSwitching() {
        System.out.println("\n" + "=".repeat(80));
        System.out.println("COMPARISON TEST 4: Switching AI Providers (OpenAI → Anthropic)");
        System.out.println("=".repeat(80));

        // ===== SPRING AI APPROACH =====
        System.out.println("\n[SPRING AI APPROACH]");
        System.out.println("Steps to switch from OpenAI to Anthropic:");
        System.out.println("  1. Change Maven dependency:");
        System.out.println("     <artifactId>spring-ai-openai-spring-boot-starter</artifactId>");
        System.out.println("     ↓");
        System.out.println("     <artifactId>spring-ai-anthropic-spring-boot-starter</artifactId>");
        System.out.println("\n  2. Update application.properties:");
        System.out.println("     spring.ai.openai.api-key=xxx");
        System.out.println("     ↓");
        System.out.println("     spring.ai.anthropic.api-key=xxx");
        System.out.println("\n  3. Service code: NO CHANGES NEEDED!");
        System.out.println("     String answer = chatModel.call(prompt)");
        System.out.println("                              .getResult()");
        System.out.println("                              .getOutput()");
        System.out.println("                              .getText();");
        System.out.println("\nTime required: ~5 minutes");
        System.out.println("Code changes: 0 lines in service layer");
        System.out.println("Risk: Low (interface stays the same)");

        // ===== RAW HTTP APPROACH =====
        System.out.println("\n[RAW HTTP APPROACH]");
        System.out.println("Steps to switch from OpenAI to Anthropic:");
        System.out.println("  1. Change API endpoint URL:");
        System.out.println("     https://api.openai.com/v1/chat/completions");
        System.out.println("     ↓");
        System.out.println("     https://api.anthropic.com/v1/messages");
        System.out.println("\n  2. Rewrite request models (different JSON structure):");
        System.out.println("     OpenAI: {\"model\", \"messages\", \"temperature\", \"max_tokens\"}");
        System.out.println("     Anthropic: {\"model\", \"messages\", \"max_tokens\", \"system\"}");
        System.out.println("\n  3. Rewrite response models (different JSON structure):");
        System.out.println("     OpenAI: response.choices[0].message.content");
        System.out.println("     Anthropic: response.content[0].text");
        System.out.println("\n  4. Update HTTP headers:");
        System.out.println("     OpenAI: \"Authorization: Bearer xxx\"");
        System.out.println("     Anthropic: \"x-api-key: xxx\" + \"anthropic-version: 2023-06-01\"");
        System.out.println("\n  5. Rewrite error handling (different error codes)");
        System.out.println("\n  6. Update all client code using the API");
        System.out.println("\nTime required: 4-8 hours");
        System.out.println("Code changes: ~100+ lines");
        System.out.println("Risk: High (manual refactoring, testing all error cases)");

        // ===== COMPARISON =====
        System.out.println("\n" + "=".repeat(80));
        System.out.println("PROVIDER SWITCHING COMPARISON:");
        System.out.println("=".repeat(80));
        System.out.println("Spring AI: Change config, keep code the same");
        System.out.println("Raw HTTP:  Rewrite entire client implementation");
        System.out.println("\nThis is the POWER of abstraction!");
        System.out.println("ChatModel interface works with ANY provider:");
        System.out.println("  - OpenAI (GPT-3.5, GPT-4)");
        System.out.println("  - Anthropic (Claude)");
        System.out.println("  - Ollama (Local models)");
        System.out.println("  - Azure OpenAI");
        System.out.println("  - Vertex AI (Google)");
        System.out.println("  - And more...");
        System.out.println("=".repeat(80) + "\n");
    }

    /**
     * Final test: Summary of key insights
     * Consolidates all learning points
     */
    @Test
    void summaryOfKeyInsights() {
        System.out.println("\n" + "=".repeat(80));
        System.out.println("SUMMARY: Why Use Spring AI Instead of Raw HTTP?");
        System.out.println("=".repeat(80));

        System.out.println("\n1. CODE SIMPLICITY:");
        System.out.println("   Spring AI: 10 lines | Raw HTTP: 150 lines");
        System.out.println("   Reduction: 93% less code");

        System.out.println("\n2. MAINTAINABILITY:");
        System.out.println("   Spring AI: Declarative configuration, single interface");
        System.out.println("   Raw HTTP: Imperative setup, multiple classes");

        System.out.println("\n3. ERROR HANDLING:");
        System.out.println("   Spring AI: Unified exception, automatic retries");
        System.out.println("   Raw HTTP: 7+ exception types, manual retry logic");

        System.out.println("\n4. PROVIDER FLEXIBILITY:");
        System.out.println("   Spring AI: Change config (5 minutes)");
        System.out.println("   Raw HTTP: Rewrite client (4-8 hours)");

        System.out.println("\n5. FEATURES:");
        System.out.println("   Spring AI: Streaming, function calling, RAG, embeddings");
        System.out.println("   Raw HTTP: Must implement everything manually");

        System.out.println("\n6. TESTING:");
        System.out.println("   Spring AI: Mock ChatModel interface");
        System.out.println("   Raw HTTP: Mock HTTP client or use WireMock");

        System.out.println("\n7. SPRING INTEGRATION:");
        System.out.println("   Spring AI: @Autowired, properties, profiles");
        System.out.println("   Raw HTTP: Manual configuration everywhere");

        System.out.println("\n" + "=".repeat(80));
        System.out.println("WHEN TO USE RAW HTTP:");
        System.out.println("=".repeat(80));
        System.out.println("  • Need provider-specific features not in Spring AI");
        System.out.println("  • Very cost-sensitive (want exact control over every parameter)");
        System.out.println("  • Learning how APIs work (educational purpose)");
        System.out.println("  • Debugging Spring AI issues");

        System.out.println("\n" + "=".repeat(80));
        System.out.println("WHEN TO USE SPRING AI:");
        System.out.println("=".repeat(80));
        System.out.println("  • Production applications");
        System.out.println("  • Need to switch providers easily");
        System.out.println("  • Want built-in retry, circuit breaker, monitoring");
        System.out.println("  • Prefer clean, maintainable code");
        System.out.println("  • Need Spring ecosystem integration");
        System.out.println("  • Want to focus on business logic, not HTTP plumbing");

        System.out.println("\n" + "=".repeat(80));
        System.out.println("CONCLUSION:");
        System.out.println("Spring AI = Best choice for 95% of use cases");
        System.out.println("Raw HTTP = Useful for learning and specific edge cases");
        System.out.println("=".repeat(80) + "\n");
    }
}
