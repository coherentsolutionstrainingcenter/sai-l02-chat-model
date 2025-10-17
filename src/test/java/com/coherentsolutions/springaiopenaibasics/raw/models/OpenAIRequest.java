package com.coherentsolutions.springaiopenaibasics.raw.models;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonProperty;

import java.util.List;

/**
 * Represents the JSON request body sent to OpenAI's chat completion API.
 *
 * WHY this class exists?
 * - OpenAI requires a specific JSON structure
 * - Spring AI builds this automatically from your Prompt and ChatOptions
 * - This demonstrates what Spring AI is doing behind the scenes
 *
 * Educational Insight:
 * When you call chatModel.call(new Prompt("Hello")), Spring AI:
 * 1. Creates an OpenAIRequest-like object
 * 2. Sets model, messages, temperature, max_tokens from configuration
 * 3. Serializes it to JSON
 * 4. Sends HTTP POST to OpenAI
 *
 * Example JSON this produces:
 * {
 *   "model": "gpt-3.5-turbo",
 *   "messages": [{"role": "user", "content": "Hello"}],
 *   "temperature": 0.7,
 *   "max_tokens": 150
 * }
 */
@JsonIgnoreProperties(ignoreUnknown = true)  // Defensive: handle API additions gracefully
@JsonInclude(JsonInclude.Include.NON_NULL)   // Don't include null fields in JSON
public class OpenAIRequest {

    /**
     * The OpenAI model to use.
     * Common values: "gpt-3.5-turbo", "gpt-4", "gpt-4-turbo"
     *
     * WHY configurable?
     * - Different models have different capabilities and costs
     * - Spring AI: spring.ai.openai.chat.options.model
     */
    @JsonProperty("model")
    private String model;

    /**
     * List of messages forming the conversation.
     * Minimum: One message with role="user"
     *
     * WHY a list?
     * - Supports multi-turn conversations
     * - Can include system messages for instructions
     * - Spring AI manages this in later branches (conversation history)
     */
    @JsonProperty("messages")
    private List<Message> messages;

    /**
     * Controls randomness (0.0 to 2.0).
     * - 0.0 = Deterministic, same answer every time
     * - 1.0 = Creative, varied responses
     * - 2.0 = Very random
     *
     * WHY 0.7 default?
     * - Balance between consistency and creativity
     * - Spring AI: spring.ai.openai.chat.options.temperature
     */
    @JsonProperty("temperature")
    private Double temperature;

    /**
     * Maximum tokens in the response.
     * Limits both cost and response length.
     *
     * WHY set this?
     * - Cost control: More tokens = more money
     * - Response size control: Prevents overly long answers
     * - Spring AI: spring.ai.openai.chat.options.maxTokens
     */
    @JsonProperty("max_tokens")
    private Integer maxTokens;

    /**
     * Number of alternative responses to generate.
     * WHY usually 1?
     * - Cost: n=3 means 3x the tokens = 3x the cost
     * - Simplicity: Most apps need one answer
     * - Use cases for n>1: A/B testing, showing alternatives
     */
    @JsonProperty("n")
    private Integer n;

    /**
     * Nucleus sampling parameter (alternative to temperature).
     * Range: 0.0 to 1.0
     *
     * WHY rarely used?
     * - Temperature is more intuitive
     * - OpenAI recommends: alter temperature OR top_p, not both
     */
    @JsonProperty("top_p")
    private Double topP;

    public OpenAIRequest() {
    }

    /**
     * Convenience constructor for basic requests.
     * WHY this constructor?
     * - 90% of cases only need model and messages
     * - Makes demo code cleaner
     */
    public OpenAIRequest(String model, List<Message> messages) {
        this.model = model;
        this.messages = messages;
    }

    // Getters and setters

    public String getModel() {
        return model;
    }

    public void setModel(String model) {
        this.model = model;
    }

    public List<Message> getMessages() {
        return messages;
    }

    public void setMessages(List<Message> messages) {
        this.messages = messages;
    }

    public Double getTemperature() {
        return temperature;
    }

    public void setTemperature(Double temperature) {
        this.temperature = temperature;
    }

    public Integer getMaxTokens() {
        return maxTokens;
    }

    public void setMaxTokens(Integer maxTokens) {
        this.maxTokens = maxTokens;
    }

    public Integer getN() {
        return n;
    }

    public void setN(Integer n) {
        this.n = n;
    }

    public Double getTopP() {
        return topP;
    }

    public void setTopP(Double topP) {
        this.topP = topP;
    }

    @Override
    public String toString() {
        return "OpenAIRequest{" +
                "model='" + model + '\'' +
                ", messages=" + messages +
                ", temperature=" + temperature +
                ", maxTokens=" + maxTokens +
                ", n=" + n +
                ", topP=" + topP +
                '}';
    }
}
