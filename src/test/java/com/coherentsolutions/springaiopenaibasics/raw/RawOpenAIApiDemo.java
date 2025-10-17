package com.coherentsolutions.springaiopenaibasics.raw;

import com.coherentsolutions.springaiopenaibasics.raw.models.Message;
import com.coherentsolutions.springaiopenaibasics.raw.models.OpenAIRequest;
import com.coherentsolutions.springaiopenaibasics.raw.models.OpenAIResponse;
import com.fasterxml.jackson.databind.ObjectMapper;

import java.io.IOException;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.Duration;
import java.util.Collections;

/**
 * Demonstrates making raw HTTP calls to OpenAI's API WITHOUT Spring AI.
 *
 * ============================================================================
 * EDUCATIONAL PURPOSE ONLY - NOT FOR PRODUCTION USE
 * ============================================================================
 *
 * WHY this class exists?
 * To show students exactly what Spring AI is doing behind the scenes.
 *
 * WHAT THIS DEMONSTRATES:
 * 1. Manual JSON request construction
 * 2. HTTP client setup and configuration
 * 3. Authorization header management
 * 4. HTTP POST request sending
 * 5. JSON response parsing
 * 6. Error handling complexity
 * 7. Extracting the actual answer from nested JSON
 *
 * COMPARISON WITH SPRING AI:
 * This class: ~150 lines of code with error handling
 * Spring AI:  ~10 lines of code
 *
 * chatModel.call(new Prompt("question"))
 *   .getResult()
 *   .getOutput()
 *   .getText()
 *
 * WHAT SPRING AI ELIMINATES:
 * ✓ Manual JSON serialization/deserialization
 * ✓ HTTP client setup and configuration
 * ✓ API endpoint URL management
 * ✓ Authorization header construction
 * ✓ Request/response model classes
 * ✓ Error handling boilerplate
 * ✓ Navigating complex nested JSON responses
 * ✓ Provider-specific API differences
 *
 * LEARNING GOALS:
 * After seeing this code, students should understand:
 * 1. The complexity that Spring AI abstracts away
 * 2. Why using an abstraction layer is valuable
 * 3. How to debug Spring AI if needed (understanding what it does)
 * 4. The real structure of OpenAI's API requests/responses
 * 5. Real-world challenge: APIs evolve and you must handle changes gracefully
 *
 * ============================================================================
 * REAL-WORLD LESSON: API Evolution
 * ============================================================================
 *
 * WHAT HAPPENED:
 * OpenAI added a "refusal" field to Message responses in 2024 for content safety.
 * Our initial implementation didn't have this field, causing:
 *   com.fasterxml.jackson.databind.exc.UnrecognizedPropertyException:
 *   Unrecognized field "refusal" (class Message), not marked as ignorable
 *
 * THE FIX:
 * Added @JsonIgnoreProperties(ignoreUnknown = true) to all model classes.
 * This tells Jackson: "Ignore fields we don't know about yet."
 *
 * WHY THIS MATTERS:
 * External APIs evolve constantly. Your integration must handle:
 * 1. New fields being added (like "refusal") ← solved by @JsonIgnoreProperties
 * 2. Fields being deprecated or removed
 * 3. Field types changing
 * 4. New required fields
 *
 * SPRING AI ADVANTAGE:
 * Spring AI handles API evolution through framework updates.
 * When OpenAI adds a field:
 * - Raw HTTP: You manually add @JsonIgnoreProperties or update models
 * - Spring AI: Just update spring-ai-openai dependency version
 *
 * This is why abstraction layers are valuable: they absorb API changes,
 * so your business logic doesn't break when APIs evolve!
 * ============================================================================
 */
public class RawOpenAIApiDemo {

    // OpenAI's chat completion endpoint
    // WHY hardcode this? In raw approach, you manage everything
    // Spring AI: This is configured internally, you never see it
    private static final String OPENAI_API_URL = "https://api.openai.com/v1/chat/completions";

    // HTTP client for sending requests
    // WHY create this manually? No Spring AI to auto-configure
    // Spring AI: Creates and configures HTTP client internally
    private final HttpClient httpClient;

    // Jackson ObjectMapper for JSON serialization/deserialization
    // WHY needed? Must convert Java objects ↔ JSON manually
    // Spring AI: Handles all JSON conversion internally
    private final ObjectMapper objectMapper;

    // OpenAI API key for authentication
    // WHY store this? Must add to every HTTP request header
    // Spring AI: Reads from spring.ai.openai.api-key automatically
    private final String apiKey;

    /**
     * Constructor initializing HTTP client and API key.
     *
     * WHY this complexity?
     * - Must manually setup HTTP client with timeouts
     * - Must read API key from environment
     * - Must create Jackson ObjectMapper
     *
     * Spring AI: All of this is done by auto-configuration
     */
    public RawOpenAIApiDemo(String apiKey) {
        if (apiKey == null || apiKey.isBlank()) {
            throw new IllegalArgumentException("API key is required");
        }
        this.apiKey = apiKey;

        // Configure HTTP client with timeouts
        // WHY manual configuration?
        // - Need to set connection timeout to avoid hanging
        // - Need to set read timeout for long AI responses
        // Spring AI: Pre-configured with sensible defaults
        this.httpClient = HttpClient.newBuilder()
                .connectTimeout(Duration.ofSeconds(30))
                .build();

        // Create Jackson ObjectMapper for JSON processing
        // WHY needed?
        // - Serialize OpenAIRequest → JSON string
        // - Deserialize JSON string → OpenAIResponse
        // Spring AI: Uses internal ObjectMapper, you never touch it
        this.objectMapper = new ObjectMapper();
    }

    /**
     * Sends a question to OpenAI and returns the answer.
     *
     * COMPARE THIS METHOD WITH Spring AI equivalent:
     * Spring AI version:
     *   return chatModel.call(new Prompt(question))
     *                   .getResult()
     *                   .getOutput()
     *                   .getText();
     *
     * This version: 50+ lines of code
     * Spring AI version: 1 line (chained method calls)
     *
     * @param question The question to ask
     * @param model The OpenAI model to use (e.g., "gpt-3.5-turbo")
     * @param temperature Randomness (0.0-2.0)
     * @param maxTokens Maximum response length
     * @return The AI's response text
     * @throws IOException If HTTP communication fails
     * @throws InterruptedException If the request is interrupted
     */
    public String getAnswer(String question, String model, double temperature, int maxTokens)
            throws IOException, InterruptedException {

        // STEP 1: Build the request object
        // WHY manual construction?
        // - Must create all the nested objects (Message, OpenAIRequest)
        // - Must set all parameters explicitly
        // Spring AI: Builds this from Prompt and application.properties
        OpenAIRequest request = buildRequest(question, model, temperature, maxTokens);

        // STEP 2: Serialize to JSON
        // WHY manual serialization?
        // - OpenAI expects JSON, not Java objects
        // - Must handle serialization errors
        // Spring AI: Serializes automatically
        String requestJson = objectMapper.writeValueAsString(request);

        // STEP 3: Build HTTP request with headers
        // WHY manual HTTP construction?
        // - Must set Content-Type header
        // - Must set Authorization header with API key
        // - Must specify POST method and endpoint URL
        // Spring AI: Builds HTTP requests internally
        HttpRequest httpRequest = HttpRequest.newBuilder()
                .uri(URI.create(OPENAI_API_URL))
                .header("Content-Type", "application/json")
                .header("Authorization", "Bearer " + apiKey)  // SECURITY: API key in every request
                .POST(HttpRequest.BodyPublishers.ofString(requestJson))
                .timeout(Duration.ofSeconds(60))  // AI responses can take time
                .build();

        // STEP 4: Send HTTP request and get response
        // WHY manual sending?
        // - Must handle HTTP errors (4xx, 5xx)
        // - Must read response body
        // - Must handle network failures
        // Spring AI: Handles all HTTP communication internally
        HttpResponse<String> httpResponse = httpClient.send(
                httpRequest,
                HttpResponse.BodyHandlers.ofString()
        );

        // STEP 5: Check HTTP status code
        // WHY manual checking?
        // - OpenAI returns 200 for success, 4xx/5xx for errors
        // - Must provide meaningful error messages
        // Spring AI: Converts HTTP errors to Spring exceptions
        if (httpResponse.statusCode() != 200) {
            throw new IOException("OpenAI API returned status code: "
                    + httpResponse.statusCode()
                    + ", body: " + httpResponse.body());
        }

        // STEP 6: Deserialize JSON response
        // WHY manual deserialization?
        // - OpenAI returns complex nested JSON
        // - Must parse into Java objects for easy access
        // Spring AI: Deserializes into ChatResponse automatically
        String responseJson = httpResponse.body();
        OpenAIResponse response = objectMapper.readValue(responseJson, OpenAIResponse.class);

        // STEP 7: Extract the answer text from nested structure
        // WHY so complex?
        // - Answer is at: response.choices[0].message.content
        // - Must navigate multiple levels
        // - Must handle nulls and empty arrays
        // Spring AI: response.getResult().getOutput().getText()
        return response.getAnswerText();
    }

    /**
     * Convenience method with default parameters.
     * WHY needed?
     * - Most calls use the same model and parameters
     * - Reduces code duplication
     * Spring AI: Reads defaults from application.properties
     */
    public String getAnswer(String question) throws IOException, InterruptedException {
        return getAnswer(
                question,
                "gpt-3.5-turbo",  // Default model
                0.7,               // Default temperature
                150                // Default max tokens
        );
    }

    /**
     * Builds the OpenAI request object.
     * WHY separate method?
     * - Demonstrates the request structure clearly
     * - Shows all the parameters OpenAI expects
     * Spring AI: You just pass a Prompt, it builds the request
     */
    private OpenAIRequest buildRequest(String question, String model,
                                       double temperature, int maxTokens) {
        // Create user message
        // WHY Message object?
        // - OpenAI requires role + content structure
        // - Supports multi-turn conversations
        Message userMessage = new Message("user", question);

        // Build complete request
        // WHY so many fields?
        // - OpenAI requires specific JSON structure
        // - Each field controls different aspects of generation
        OpenAIRequest request = new OpenAIRequest(
                model,
                Collections.singletonList(userMessage)
        );
        request.setTemperature(temperature);
        request.setMaxTokens(maxTokens);

        return request;
    }

    /**
     * Alternative method that returns the full response with metadata.
     * WHY useful?
     * - Access to token usage information
     * - Access to finish reason
     * - Access to response ID for logging
     * Spring AI: ChatResponse provides all this metadata
     */
    public OpenAIResponse getDetailedResponse(String question)
            throws IOException, InterruptedException {

        OpenAIRequest request = buildRequest(question, "gpt-3.5-turbo", 0.7, 150);
        String requestJson = objectMapper.writeValueAsString(request);

        HttpRequest httpRequest = HttpRequest.newBuilder()
                .uri(URI.create(OPENAI_API_URL))
                .header("Content-Type", "application/json")
                .header("Authorization", "Bearer " + apiKey)
                .POST(HttpRequest.BodyPublishers.ofString(requestJson))
                .timeout(Duration.ofSeconds(60))
                .build();

        HttpResponse<String> httpResponse = httpClient.send(
                httpRequest,
                HttpResponse.BodyHandlers.ofString()
        );

        if (httpResponse.statusCode() != 200) {
            throw new IOException("OpenAI API returned status code: "
                    + httpResponse.statusCode()
                    + ", body: " + httpResponse.body());
        }

        return objectMapper.readValue(httpResponse.body(), OpenAIResponse.class);
    }
}
