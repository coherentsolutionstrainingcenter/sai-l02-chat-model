package com.coherentsolutions.springaiopenaibasics.raw.models;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;

/**
 * Represents a single choice (response) from OpenAI's API.
 *
 * WHY "Choice"?
 * - OpenAI can return multiple alternative responses (n parameter)
 * - Each alternative is a "choice"
 * - By default, n=1, so you get one choice
 *
 * Educational Note:
 * Spring AI's ChatResponse contains a list of Generation objects.
 * Each Generation corresponds to one Choice from OpenAI.
 * Usually you just need: response.getResult().getOutput().getText()
 * which gets the first choice's message content.
 *
 * DEFENSIVE PROGRAMMING:
 * @JsonIgnoreProperties(ignoreUnknown = true) handles API evolution gracefully.
 * OpenAI may add fields like logprobs, audio, etc. in the future.
 */
@JsonIgnoreProperties(ignoreUnknown = true)
public class Choice {

    /**
     * Index of this choice (0-based).
     * WHY needed?
     * - When requesting multiple alternatives (n > 1)
     * - Identifies which response this is
     */
    @JsonProperty("index")
    private int index;

    /**
     * The actual AI-generated message.
     * WHY Message object?
     * - Contains both role ("assistant") and the actual text content
     * - Maintains conversation structure
     */
    @JsonProperty("message")
    private Message message;

    /**
     * Reason why generation stopped.
     * Common values:
     * - "stop": Natural completion point
     * - "length": Hit max_tokens limit (response was cut off)
     * - "content_filter": Content policy violation
     *
     * WHY important?
     * - "length" means you might want to increase max_tokens
     * - "content_filter" means you need to adjust your prompt
     * - Spring AI exposes this in FinishReason enum
     */
    @JsonProperty("finish_reason")
    private String finishReason;

    public Choice() {
    }

    public int getIndex() {
        return index;
    }

    public void setIndex(int index) {
        this.index = index;
    }

    public Message getMessage() {
        return message;
    }

    public void setMessage(Message message) {
        this.message = message;
    }

    public String getFinishReason() {
        return finishReason;
    }

    public void setFinishReason(String finishReason) {
        this.finishReason = finishReason;
    }

    @Override
    public String toString() {
        return "Choice{" +
                "index=" + index +
                ", message=" + message +
                ", finishReason='" + finishReason + '\'' +
                '}';
    }
}
