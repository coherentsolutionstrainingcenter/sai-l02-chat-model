# Raw HTTP API Demonstration

## Overview

This package demonstrates what **Spring AI does behind the scenes** by implementing the same functionality using raw HTTP API calls to OpenAI.

**Educational Purpose Only - Not for Production Use**

## What's Included

### Model Classes (`models/` package)

These classes represent OpenAI's JSON request/response structure:

- **`Message.java`** - One message with role (user/assistant) and content
- **`Usage.java`** - Token usage information for cost tracking
- **`Choice.java`** - One AI response (OpenAI can return multiple alternatives)
- **`OpenAIRequest.java`** - Complete request structure sent to OpenAI
- **`OpenAIResponse.java`** - Complete response structure received from OpenAI

### Demo Client

- **`RawOpenAIApiDemo.java`** - Manual HTTP client showing all the steps:
  1. Build JSON request manually
  2. Configure HTTP client with timeouts
  3. Add authorization headers
  4. Send HTTP POST request
  5. Parse JSON response
  6. Extract answer from nested structure

### Tests

- **`RawOpenAIApiDemoTest.java`** - Basic functionality tests
- **`SpringAIvsRawAPIComparisonTest.java`** - Side-by-side comparison with Spring AI

## Running the Demonstrations

### Quick Test - Verify Raw HTTP Works

```bash
./mvnw test -Dtest=RawOpenAIApiDemoTest
```

**What this shows**: The raw HTTP approach works but requires significant code.

### Full Comparison - Spring AI vs Raw HTTP

```bash
./mvnw test -Dtest=SpringAIvsRawAPIComparisonTest
```

**What this shows**:
- Test 1: Both approaches answer the same question
- Test 2: Both provide the same metadata access
- Test 3: Error handling complexity comparison
- Test 4: Provider switching effort comparison
- Test 5: Comprehensive summary

### Run Specific Comparison

```bash
# Just the basic comparison
./mvnw test -Dtest=SpringAIvsRawAPIComparisonTest#compareBasicQuestionAnswering

# Just the metadata comparison
./mvnw test -Dtest=SpringAIvsRawAPIComparisonTest#compareMetadataAccess

# Just the summary
./mvnw test -Dtest=SpringAIvsRawAPIComparisonTest#summaryOfKeyInsights
```

## What You'll Learn

### 1. Code Complexity

**Spring AI Approach** (from `OpenAIServiceImpl.java`):
```java
Prompt prompt = new Prompt(question);
ChatResponse response = chatModel.call(prompt);
return response.getResult().getOutput().getText();
```

**Raw HTTP Approach** (from `RawOpenAIApiDemo.java`):
```java
// 1. Build request
OpenAIRequest request = new OpenAIRequest(model, messages);
request.setTemperature(temperature);
request.setMaxTokens(maxTokens);

// 2. Serialize to JSON
String requestJson = objectMapper.writeValueAsString(request);

// 3. Build HTTP request
HttpRequest httpRequest = HttpRequest.newBuilder()
    .uri(URI.create(OPENAI_API_URL))
    .header("Content-Type", "application/json")
    .header("Authorization", "Bearer " + apiKey)
    .POST(HttpRequest.BodyPublishers.ofString(requestJson))
    .timeout(Duration.ofSeconds(60))
    .build();

// 4. Send request
HttpResponse<String> httpResponse = httpClient.send(httpRequest, ...);

// 5. Check status
if (httpResponse.statusCode() != 200) {
    throw new IOException("Error: " + httpResponse.statusCode());
}

// 6. Parse response
OpenAIResponse response = objectMapper.readValue(httpResponse.body(), ...);

// 7. Extract answer
return response.getChoices().get(0).getMessage().getContent();
```

**Result**: Spring AI = 3 lines, Raw HTTP = 40+ lines

### 2. Class Count

- **Spring AI**: 2 classes (service interface + implementation)
- **Raw HTTP**: 7 classes (demo client + 6 model classes)

### 3. Error Handling

- **Spring AI**: 1 exception type (`OpenAIServiceException`)
- **Raw HTTP**: 7+ exception types (IOException, InterruptedException, JsonProcessingException, HTTP errors, etc.)

### 4. Provider Switching

**To switch from OpenAI to Anthropic (Claude)**:

**Spring AI**:
1. Change dependency in `pom.xml`
2. Update `application.properties`
3. No code changes needed!

**Time**: 5 minutes

**Raw HTTP**:
1. Change API endpoint URL
2. Rewrite all request models (different JSON structure)
3. Rewrite all response models (different JSON structure)
4. Update HTTP headers (different auth mechanism)
5. Update error handling (different error codes)

**Time**: 4-8 hours

## Key Insights

### What Spring AI Eliminates

1. ✅ **Manual JSON serialization/deserialization** - 6 model classes
2. ✅ **HTTP client setup and configuration** - timeouts, connection pools
3. ✅ **Authorization header management** - API key handling
4. ✅ **Request/response construction** - building complex nested structures
5. ✅ **Error handling boilerplate** - 7+ exception types → 1 exception
6. ✅ **Provider-specific differences** - OpenAI vs Anthropic vs Ollama
7. ✅ **API endpoint URL management** - different URLs for different providers

### When to Use Each Approach

**Use Spring AI** (95% of cases):
- Production applications
- Need to switch providers easily
- Want built-in retry/circuit breaker
- Prefer clean, maintainable code
- Need Spring ecosystem integration
- Want to focus on business logic

**Use Raw HTTP** (5% of cases):
- Learning how AI APIs work (this demonstration!)
- Provider-specific features not in Spring AI
- Extreme performance optimization
- Debugging Spring AI issues
- Very cost-sensitive scenarios requiring exact control

## Educational Flow

### For Students

1. **Read** `RawOpenAIApiDemo.java` to understand the manual process
2. **Compare** with `OpenAIServiceImpl.java` in main source
3. **Run** `SpringAIvsRawAPIComparisonTest` to see both approaches work
4. **Appreciate** the 85% code reduction Spring AI provides
5. **Use** Spring AI confidently in your projects

### For Instructors

1. **Show** both files side-by-side in IDE
2. **Run** comparison tests with students watching the output
3. **Count** lines of code together
4. **Discuss** trade-offs between control and convenience
5. **Emphasize** that both approaches produce identical results

## Common Questions

### Q: Should I ever use raw HTTP in production?

**A**: Rarely. Use Spring AI unless you need provider-specific features not available in Spring AI.

### Q: Does Spring AI hide important information?

**A**: No! Spring AI exposes all metadata (token usage, finish reason, etc.) through `ChatResponse.getMetadata()`.

### Q: Is Spring AI slower than raw HTTP?

**A**: Negligible difference. The network call to OpenAI (500ms-2s) dominates any abstraction overhead (<1ms).

### Q: Can I use Spring AI with other providers?

**A**: Yes! Spring AI supports:
- OpenAI (GPT-3.5, GPT-4)
- Anthropic (Claude)
- Ollama (local models)
- Azure OpenAI
- Vertex AI (Google)
- Mistral AI
- Perplexity AI

### Q: What if Spring AI doesn't support a feature I need?

**A**:
1. Check if it's configurable via `ChatOptions`
2. Check Spring AI documentation for provider-specific options
3. Consider contributing to Spring AI (open source!)
4. Last resort: use raw HTTP for that specific feature

## Next Steps

After understanding this demonstration:

1. **Appreciate** Spring AI's abstraction value
2. **Move to Branch 3** - Creating REST controllers
3. **Never look back** at raw HTTP (unless debugging)
4. **Focus on business logic** instead of HTTP plumbing

## Related Documentation

- [`docs/branches/02-explore-llm-capabilities.md`](../../../../docs/branches/02-explore-llm-capabilities.md) - Full branch documentation
- [Spring AI Reference](https://docs.spring.io/spring-ai/reference/) - Official Spring AI docs
- [OpenAI API Reference](https://platform.openai.com/docs/api-reference) - OpenAI's actual API

---

**Remember**: This code demonstrates complexity. Spring AI eliminates complexity. Use Spring AI in production!
