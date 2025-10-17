package com.coherentsolutions.springaiopenaibasics.raw.models;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;

import java.util.List;

/**
 * Represents the JSON response from OpenAI's chat completion API.
 *
 * DEFENSIVE PROGRAMMING:
 * @JsonIgnoreProperties(ignoreUnknown = true) is critical for API integrations!
 * - OpenAI adds new fields regularly (service_tier, system_fingerprint variations, etc.)
 * - Without this annotation, any new field breaks your application
 * - With this annotation, new fields are safely ignored
 * - Spring AI handles this automatically through version updates
 *
 * WHY this class exists?
 * - OpenAI returns a complex nested JSON structure
 * - Spring AI parses this automatically into ChatResponse
 * - This demonstrates the complexity Spring AI handles for you
 *
 * Educational Insight:
 * When Spring AI receives the HTTP response, it:
 * 1. Deserializes this JSON into internal objects
 * 2. Wraps it in a ChatResponse with Generation objects
 * 3. Provides convenient methods like getResult().getOutput().getText()
 *
 * To extract the answer manually, you'd need:
 * response.getChoices().get(0).getMessage().getContent()
 *
 * Example JSON OpenAI returns:
 * {
 *   "id": "chatcmpl-123",
 *   "object": "chat.completion",
 *   "created": 1677652288,
 *   "model": "gpt-3.5-turbo",
 *   "choices": [{
 *     "index": 0,
 *     "message": {"role": "assistant", "content": "Hello! How can I help?"},
 *     "finish_reason": "stop"
 *   }],
 *   "usage": {
 *     "prompt_tokens": 9,
 *     "completion_tokens": 12,
 *     "total_tokens": 21
 *   }
 * }
 */
@JsonIgnoreProperties(ignoreUnknown = true)
public class OpenAIResponse {

    /**
     * Unique identifier for this completion.
     * WHY useful?
     * - Debugging and logging
     * - Tracking specific requests
     * - OpenAI support inquiries
     */
    @JsonProperty("id")
    private String id;

    /**
     * Type of object returned (always "chat.completion" for chat API).
     * WHY included?
     * - OpenAI's API design pattern
     * - Useful for generic response handling
     */
    @JsonProperty("object")
    private String object;

    /**
     * Unix timestamp when this completion was created.
     * WHY important?
     * - Tracking response times
     * - Logging and monitoring
     * - Debugging timeout issues
     */
    @JsonProperty("created")
    private long created;

    /**
     * The model that generated this response.
     * WHY might differ from request?
     * - OpenAI might use a newer version
     * - Example: request "gpt-3.5-turbo" → response "gpt-3.5-turbo-0613"
     */
    @JsonProperty("model")
    private String model;

    /**
     * List of generated responses.
     * WHY a list?
     * - When n > 1, you get multiple alternative responses
     * - Usually just one choice (n=1 by default)
     *
     * THIS IS WHERE THE ACTUAL AI RESPONSE IS!
     * choices[0].message.content contains the answer
     */
    @JsonProperty("choices")
    private List<Choice> choices;

    /**
     * Token usage information for billing.
     * WHY critical?
     * - Direct cost tracking
     * - Optimization decisions
     * - Budget monitoring
     *
     * Spring AI exposes this via ChatResponse.getMetadata()
     */
    @JsonProperty("usage")
    private Usage usage;

    /**
     * System fingerprint for backend configuration.
     * WHY included?
     * - OpenAI can track their system versions
     * - Reproducibility and debugging
     * - Usually can be ignored in applications
     */
    @JsonProperty("system_fingerprint")
    private String systemFingerprint;

    public OpenAIResponse() {
    }

    /**
     * Convenience method to extract the answer text.
     * WHY needed?
     * - Demonstrates the complexity of getting the actual answer
     * - Shows what Spring AI's getResult().getOutput().getText() does
     *
     * This replaces the long chain:
     * response.getChoices().get(0).getMessage().getContent()
     */
    public String getAnswerText() {
        if (choices == null || choices.isEmpty()) {
            return null;
        }
        Message message = choices.get(0).getMessage();
        return message != null ? message.getContent() : null;
    }

    // Getters and setters

    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

    public String getObject() {
        return object;
    }

    public void setObject(String object) {
        this.object = object;
    }

    public long getCreated() {
        return created;
    }

    public void setCreated(long created) {
        this.created = created;
    }

    public String getModel() {
        return model;
    }

    public void setModel(String model) {
        this.model = model;
    }

    public List<Choice> getChoices() {
        return choices;
    }

    public void setChoices(List<Choice> choices) {
        this.choices = choices;
    }

    public Usage getUsage() {
        return usage;
    }

    public void setUsage(Usage usage) {
        this.usage = usage;
    }

    public String getSystemFingerprint() {
        return systemFingerprint;
    }

    public void setSystemFingerprint(String systemFingerprint) {
        this.systemFingerprint = systemFingerprint;
    }

    @Override
    public String toString() {
        return "OpenAIResponse{" +
                "id='" + id + '\'' +
                ", object='" + object + '\'' +
                ", created=" + created +
                ", model='" + model + '\'' +
                ", choices=" + choices +
                ", usage=" + usage +
                ", systemFingerprint='" + systemFingerprint + '\'' +
                '}';
    }
}
