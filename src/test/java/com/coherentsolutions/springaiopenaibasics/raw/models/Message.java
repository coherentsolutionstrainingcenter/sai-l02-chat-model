package com.coherentsolutions.springaiopenaibasics.raw.models;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;

/**
 * Represents a message in OpenAI's chat completion API.
 *
 * WHY this structure?
 * - OpenAI's API requires messages in this exact format
 * - Spring AI creates these automatically from your Prompt
 * - This demonstrates what happens under the hood
 *
 * Educational Note:
 * When you use Spring AI's ChatModel, it automatically:
 * 1. Creates a Message object with role="user"
 * 2. Sets the content to your question
 * 3. Serializes it to JSON
 * 4. Includes it in the HTTP request body
 *
 * IMPORTANT: API Evolution Lesson
 * WHY @JsonIgnoreProperties(ignoreUnknown = true)?
 * - OpenAI's API evolves over time and adds new fields
 * - Example: "refusal" field was added in 2024 for safety features
 * - Without ignoreUnknown=true, Jackson throws UnrecognizedPropertyException
 * - This is defensive programming - handles future API changes gracefully
 * - Spring AI handles this automatically through framework updates!
 *
 * Real-World Challenge:
 * When integrating with external APIs, you must handle:
 * 1. New fields being added (like "refusal")
 * 2. Deprecated fields being removed
 * 3. Field type changes
 * This annotation solves problem #1: ignores fields we don't know about yet.
 */
@JsonIgnoreProperties(ignoreUnknown = true)
public class Message {

    /**
     * Role of the message sender.
     * Common values:
     * - "system": Sets behavior/personality of the AI
     * - "user": The human's input/question
     * - "assistant": Previous AI responses (for conversation history)
     *
     * WHY @JsonProperty annotation?
     * - Ensures Jackson serializes this field correctly
     * - Makes the mapping explicit and prevents refactoring issues
     */
    @JsonProperty("role")
    private String role;

    /**
     * The actual text content of the message.
     * This is what the AI will read and respond to.
     */
    @JsonProperty("content")
    private String content;

    /**
     * Refusal message if the model refused to generate content.
     * Added by OpenAI in 2024 for content policy enforcement.
     *
     * WHY this field exists?
     * - OpenAI models can refuse to answer certain questions
     * - Examples: harmful content, illegal activities, PII requests
     * - When refused, this field contains the refusal reason
     * - content field will be null in refusal cases
     *
     * API Evolution Example:
     * This field was added AFTER our initial implementation!
     * Without @JsonIgnoreProperties(ignoreUnknown = true), our code would break.
     * This demonstrates why defensive JSON parsing is critical.
     *
     * Spring AI Advantage:
     * Spring AI gets updated to handle new fields like this.
     * You just update the Spring AI version - no code changes needed!
     */
    @JsonProperty("refusal")
    private String refusal;

    // Default constructor required for Jackson deserialization
    public Message() {
    }

    /**
     * WHY provide a constructor?
     * Makes it easier to create Message objects in our demo code.
     * Spring AI does this internally when you call ChatModel.call()
     */
    public Message(String role, String content) {
        this.role = role;
        this.content = content;
    }

    public String getRole() {
        return role;
    }

    public void setRole(String role) {
        this.role = role;
    }

    public String getContent() {
        return content;
    }

    public void setContent(String content) {
        this.content = content;
    }

    public String getRefusal() {
        return refusal;
    }

    public void setRefusal(String refusal) {
        this.refusal = refusal;
    }

    @Override
    public String toString() {
        return "Message{role='" + role + "', content='" + content + "', refusal='" + refusal + "'}";
    }
}
