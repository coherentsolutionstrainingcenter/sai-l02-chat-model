package com.coherentsolutions.springaiopenaibasics.raw.models;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;

/**
 * Represents token usage information from OpenAI's API response.
 *
 * WHY this matters?
 * - Tokens = how OpenAI bills you
 * - Spring AI's ChatResponse.Metadata exposes this information
 * - Understanding token usage helps control costs
 *
 * Educational Note:
 * Tokens are not words! A token is approximately:
 * - 1 token ≈ 4 characters in English
 * - 1 token ≈ ¾ of a word
 * Example: "Hello world!" = 3 tokens
 *
 * DEFENSIVE PROGRAMMING:
 * @JsonIgnoreProperties(ignoreUnknown = true) handles future billing fields.
 * OpenAI may add fields like prompt_tokens_details, completion_tokens_details, etc.
 */
@JsonIgnoreProperties(ignoreUnknown = true)
public class Usage {

    /**
     * Number of tokens in your input (the question).
     * WHY track this?
     * - Longer questions cost more
     * - Helps optimize prompt design
     */
    @JsonProperty("prompt_tokens")
    private int promptTokens;

    /**
     * Number of tokens in the AI's response.
     * WHY track this?
     * - This is usually the larger cost component
     * - max_tokens parameter controls this upper limit
     */
    @JsonProperty("completion_tokens")
    private int completionTokens;

    /**
     * Total tokens used (prompt + completion).
     * WHY track this?
     * - Direct indicator of cost for this request
     * - Useful for budgeting and monitoring
     */
    @JsonProperty("total_tokens")
    private int totalTokens;

    public Usage() {
    }

    public int getPromptTokens() {
        return promptTokens;
    }

    public void setPromptTokens(int promptTokens) {
        this.promptTokens = promptTokens;
    }

    public int getCompletionTokens() {
        return completionTokens;
    }

    public void setCompletionTokens(int completionTokens) {
        this.completionTokens = completionTokens;
    }

    public int getTotalTokens() {
        return totalTokens;
    }

    public void setTotalTokens(int totalTokens) {
        this.totalTokens = totalTokens;
    }

    @Override
    public String toString() {
        return "Usage{" +
                "promptTokens=" + promptTokens +
                ", completionTokens=" + completionTokens +
                ", totalTokens=" + totalTokens +
                '}';
    }
}
