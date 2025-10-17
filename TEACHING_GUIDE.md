# Teaching Guide: Branch 2 - Spring AI vs Raw HTTP API

## Quick Start for Instructors

This guide helps instructors effectively teach Branch 2, which demonstrates what Spring AI abstracts away by comparing it with raw HTTP API calls.

## Lesson Structure (60-90 minutes)

### Part 1: Introduction (10 minutes)

**Learning Question**: "What does Spring AI actually do when you call `chatModel.call()`?"

**Hook**:
> "We're going to peek under the hood of Spring AI to see what magic it's performing. Spoiler: It's not magic—it's 150 lines of HTTP code you don't have to write."

**Setup**:
1. Open the project in IDE
2. Navigate to `src/main/java/.../services/OpenAIServiceImpl.java`
3. Show the 10-line `getAnswer()` method
4. Ask: "What's happening in that one call to `chatModel.call()`?"

### Part 2: Live Code Walkthrough (20 minutes)

**Show the Raw HTTP Implementation**:

1. **Open**: `src/test/java/.../raw/models/OpenAIRequest.java`
   - **Point out**: This is what Spring AI builds from your `Prompt`
   - **Show**: model, messages, temperature, maxTokens fields
   - **Ask**: "How many parameters can you configure?"

2. **Open**: `src/test/java/.../raw/models/OpenAIResponse.java`
   - **Point out**: This is what OpenAI returns
   - **Show**: Nested structure: `response.choices[0].message.content`
   - **Ask**: "How would you extract the answer text?"

3. **Open**: `src/test/java/.../raw/RawOpenAIApiDemo.java`
   - **Walk through** the `getAnswer()` method line by line:
     - Build request object (5 lines)
     - Serialize to JSON (1 line)
     - Build HTTP request with headers (8 lines)
     - Send request (3 lines)
     - Check HTTP status (5 lines)
     - Deserialize response (2 lines)
     - Extract answer (1 line)
   - **Count**: ~40 lines total
   - **Compare**: Spring AI does this in 1 line

4. **Open**: `src/main/java/.../services/OpenAIServiceImpl.java` again
   - **Show**: 3 lines of actual logic
   - **Ask**: "Which would you rather maintain?"

### Part 3: Live Demonstration (15 minutes)

**Run the Comparison Tests**:

```bash
# Terminal in IDE
./mvnw test -Dtest=SpringAIvsRawAPIComparisonTest#compareBasicQuestionAnswering
```

**What Students See**:
```
================================================================================
COMPARISON TEST 1: Basic Question Answering
================================================================================

[SPRING AI APPROACH]
Code required:
  String answer = springAiService.getAnswer(question);

Executing...
Response: 2+2 equals 4.
Time taken: 1250ms
Lines of code in service: ~10

[RAW HTTP API APPROACH]
Code required:
  1. Create Message object
  2. Create OpenAIRequest object
  3. Serialize to JSON
  4. Build HTTP request with headers
  5. Send HTTP POST request
  6. Parse JSON response
  7. Extract answer from nested structure

Executing...
Response: 2+2 equals 4.
Time taken: 1280ms
Lines of code in client: ~150
Additional classes needed: 6 (model classes)

================================================================================
COMPARISON RESULTS:
================================================================================
Both approaches returned valid answers:
  Spring AI:  "2+2 equals 4."
  Raw HTTP:   "2+2 equals 4."

Code Complexity:
  Spring AI:  1 service class, ~10 lines
  Raw HTTP:   7 classes total, ~150 lines

Maintainability:
  Spring AI:  High (declarative configuration)
  Raw HTTP:   Low (imperative setup)
================================================================================
```

**Discussion Points**:
- Both produce identical results
- Spring AI: 93% less code
- Same execution time
- Which is more maintainable?

### Part 4: Provider Switching Demo (10 minutes)

**Run**:
```bash
./mvnw test -Dtest=SpringAIvsRawAPIComparisonTest#compareProviderSwitching
```

**Key Output**:
```
[SPRING AI APPROACH]
Steps to switch from OpenAI to Anthropic:
  1. Change Maven dependency
  2. Update application.properties
  3. Service code: NO CHANGES NEEDED!

Time required: ~5 minutes

[RAW HTTP APPROACH]
Steps to switch from OpenAI to Anthropic:
  1. Change API endpoint URL
  2. Rewrite request models (different JSON structure)
  3. Rewrite response models (different JSON structure)
  4. Update HTTP headers (different auth mechanism)
  5. Update error handling (different error codes)

Time required: 4-8 hours
```

**Ask Students**: "You're building a startup. OpenAI announces a 10x price increase tomorrow. Which approach gives you options?"

### Part 5: Error Handling Discussion (10 minutes)

**Run**:
```bash
./mvnw test -Dtest=SpringAIvsRawAPIComparisonTest#compareErrorHandling
```

**Discussion Topics**:

1. **Exception Types**
   - Spring AI: 1 (`OpenAIServiceException`)
   - Raw HTTP: 7+ (IOException, InterruptedException, JsonProcessingException, HTTP errors, etc.)

2. **Error Scenarios**
   - Network failure
   - API authentication error
   - Rate limit exceeded
   - Malformed JSON response
   - Timeout

3. **Question**: "How would you handle each error type differently in raw HTTP?"

### Part 6: Summary & Q&A (15 minutes)

**Run the Summary Test**:
```bash
./mvnw test -Dtest=SpringAIvsRawAPIComparisonTest#summaryOfKeyInsights
```

**Key Takeaways** (displayed in test output):
1. **Code Simplicity**: 93% reduction
2. **Maintainability**: Declarative vs. imperative
3. **Error Handling**: Unified vs. fragmented
4. **Provider Flexibility**: 5 minutes vs. 8 hours
5. **Features**: Built-in vs. manual implementation
6. **Testing**: Mock interface vs. mock HTTP client
7. **Spring Integration**: Native vs. manual

**Final Question**: "When would you use raw HTTP instead of Spring AI?"

**Expected Answers**:
- Learning (this exercise!)
- Debugging Spring AI issues
- Provider-specific features not in Spring AI
- Very edge cases (< 5% of scenarios)

**Correct Answer**: "Almost never in production. Spring AI is the right choice 95% of the time."

## Interactive Activities

### Activity 1: Line Count Challenge (5 minutes)

**Task**: Students count lines of code in each approach

**Files to Count**:
- Spring AI: `OpenAIServiceImpl.java` (logic only, exclude comments)
- Raw HTTP: `RawOpenAIApiDemo.java` + all model classes

**Expected Results**:
- Spring AI: ~10 lines
- Raw HTTP: ~470 lines
- Reduction: 98%

### Activity 2: Find the Answer (5 minutes)

**Task**: Given a JSON response, extract the answer text

**Raw HTTP Approach**:
```java
String answer = response
    .getChoices()
    .get(0)
    .getMessage()
    .getContent();
```

**Spring AI Approach**:
```java
String answer = response
    .getResult()
    .getOutput()
    .getText();
```

**Discussion**: Both are nested, but Spring AI's is abstracted and consistent across providers.

### Activity 3: Error Handling Exercise (10 minutes)

**Scenario**: API key is invalid

**Raw HTTP**:
- HTTP 401 status code
- Must check `statusCode()`
- Must read error body
- Must parse error JSON
- Must throw appropriate exception

**Spring AI**:
- Throws `OpenAIServiceException`
- Contains meaningful message
- Includes original cause
- One try-catch handles it

**Question**: "How many places in your code handle errors?"

### Activity 4: Provider Switching Simulation (10 minutes)

**Task**: Walk through switching from OpenAI to Anthropic

**Spring AI**:
1. Open `pom.xml`
2. Change dependency: `spring-ai-openai` → `spring-ai-anthropic`
3. Open `application.properties`
4. Change: `spring.ai.openai.api-key` → `spring.ai.anthropic.api-key`
5. Done! No code changes.

**Raw HTTP**:
1. Change endpoint URL
2. Update all request model classes
3. Update all response model classes
4. Change authorization header format
5. Update error codes handling
6. Test everything again

**Question**: "Which approach gives you negotiating power with AI providers?"

## Common Student Questions

### Q1: "Is Spring AI slower than raw HTTP?"

**Answer**:
- Network latency (500ms-2s) dominates any overhead
- Spring AI overhead: < 1ms
- Shows both approaches have similar execution times in tests
- Trade 1ms for 150 lines of code? Worth it!

### Q2: "What if I need a feature Spring AI doesn't support?"

**Answer**:
1. Check `ChatOptions` for configurable parameters
2. Check Spring AI docs for provider-specific options
3. Consider contributing to Spring AI (it's open source!)
4. Last resort: Use raw HTTP for that specific feature only
5. Example: Branch 13 shows low-level API access within Spring AI

### Q3: "Should I learn raw HTTP first before Spring AI?"

**Answer**:
- Understanding the structure helps (this branch!)
- But don't need to master raw HTTP to use Spring AI
- Analogy: You don't need to know TCP/IP to use web browsers
- This branch gives you enough understanding for debugging

### Q4: "Does Spring AI work with all AI providers?"

**Answer** (from course):
- ✅ OpenAI (GPT-3.5, GPT-4)
- ✅ Anthropic (Claude) - Branch 11
- ✅ Ollama (local models) - Branch 12
- ✅ Mistral AI - Branch 17
- ✅ Perplexity AI - Branch 16
- ✅ Azure OpenAI
- ✅ Vertex AI (Google)

### Q5: "Can I see the actual HTTP requests Spring AI makes?"

**Answer**: Yes!
1. Set logging level in `application.properties`:
   ```properties
   logging.level.org.springframework.ai=DEBUG
   ```
2. Shows request/response JSON in console
3. Useful for debugging
4. Don't use in production (logs API keys!)

## Assessment Ideas

### Quiz Questions

1. **Multiple Choice**: How many lines of code does Spring AI eliminate for basic AI calls?
   - A) 10 lines
   - B) 50 lines
   - C) 150 lines ✅
   - D) 500 lines

2. **True/False**: Raw HTTP gives you more control than Spring AI.
   - **False** - Spring AI provides `ChatOptions` for configuration

3. **Short Answer**: Name 3 advantages of Spring AI over raw HTTP.
   - Code simplicity (93% reduction)
   - Provider flexibility (switch in 5 minutes)
   - Unified error handling (1 exception type)

### Coding Exercise

**Task**: "Add temperature parameter to the raw HTTP client"

**Solution**: Students modify `RawOpenAIApiDemo.java` to add temperature
- Shows how much work is required
- Compare to Spring AI: already configured in `application.properties`

### Discussion Prompt

"Your company is building an AI-powered customer service chatbot. The CTO wants to switch AI providers every quarter to optimize costs. Which approach would you recommend and why?"

**Expected Answer**: Spring AI, because provider switching takes 5 minutes vs. rewriting the entire client.

## Additional Resources

### For Students
- [`docs/branches/02-explore-llm-capabilities.md`](docs/branches/02-explore-llm-capabilities.md) - Full documentation
- [`src/test/java/.../raw/README.md`](src/test/java/com/coherentsolutions/springaiopenaibasics/raw/README.md) - Quick start guide
- [Spring AI Reference](https://docs.spring.io/spring-ai/reference/)
- [OpenAI API Reference](https://platform.openai.com/docs/api-reference)

### For Instructors
- `IMPLEMENTATION_SUMMARY.md` - Technical details
- `TEACHING_GUIDE.md` - This guide
- Test classes with built-in comparisons

## Success Criteria

By the end of this lesson, students should be able to:

1. ✅ **Explain** what Spring AI does when you call `chatModel.call()`
2. ✅ **Describe** the OpenAI JSON request/response structure
3. ✅ **Compare** Spring AI and raw HTTP approaches
4. ✅ **Justify** using Spring AI for production projects
5. ✅ **Recognize** when raw HTTP might be appropriate (rarely!)
6. ✅ **Appreciate** abstraction layers in software engineering

## Tips for Effective Teaching

### Do's ✅
- Run tests live in class - output is designed for learning
- Show code side-by-side in split-screen IDE
- Count lines of code together
- Discuss trade-offs openly
- Emphasize that both approaches work

### Don'ts ❌
- Don't dismiss raw HTTP as "wrong" - it has educational value
- Don't skip the comparison tests - they're the heart of the lesson
- Don't rush through error handling - it's a key differentiator
- Don't forget to mention provider flexibility - it's crucial

### Engagement Techniques
1. **Before/After Comparison**: Show Spring AI first, then raw HTTP - creates "aha!" moment
2. **Live Coding**: Let students see the complexity unfold
3. **Pair Discussion**: "Would you rather maintain 10 lines or 150 lines?"
4. **Real-World Scenario**: "Your startup needs to switch providers..."

## Timing Variants

### 45-Minute Version (Fast)
- Introduction: 5 min
- Code walkthrough: 10 min
- Run basic comparison test: 10 min
- Discussion: 15 min
- Summary: 5 min

### 90-Minute Version (Comprehensive)
- Full lesson structure above

### 2-Hour Workshop Version
- Add hands-on coding exercises
- Let students modify raw HTTP code
- Group project: Compare provider APIs

## Follow-Up Assignments

### Homework 1: Documentation Review
**Task**: Read `docs/branches/02-explore-llm-capabilities.md` and answer questions:
1. What are the 5 model classes and what does each represent?
2. How does Spring AI simplify error handling?
3. When would you choose raw HTTP over Spring AI?

### Homework 2: Code Analysis
**Task**: Count lines of code in both approaches and create a comparison table

### Homework 3: Research
**Task**: Research one other AI provider (Anthropic, Ollama) and describe how the raw HTTP approach would differ

### Homework 4: Reflection
**Task**: Write a 500-word reflection on "The Value of Abstraction in Software Engineering"

## Next Steps

After completing Branch 2, students should:

1. ✅ Deeply understand Spring AI's value
2. ✅ Appreciate abstraction layers
3. ➡️ Move to Branch 3: Creating REST Controllers
4. ➡️ Continue building on Spring AI foundation

**Branch 3 Preview**: "Now that you understand Spring AI abstracts HTTP for AI APIs, we'll see how Spring MVC abstracts HTTP for web APIs. The pattern repeats: good abstractions simplify complexity without sacrificing power."

---

## Instructor Checklist

Before teaching this lesson:

- [ ] Clone project and ensure it compiles
- [ ] Set `OPENAI_API_KEY` environment variable
- [ ] Run all comparison tests to verify they work
- [ ] Review documentation files
- [ ] Prepare IDE with split-screen for code comparison
- [ ] Test API key and ensure it works
- [ ] Budget for API costs (~$0.01 per test run)
- [ ] Prepare backup slides if live coding fails

## Contact & Feedback

For questions or improvements to this teaching guide, please see the course repository.

**Remember**: The goal isn't to teach students how to write raw HTTP clients—it's to help them understand and appreciate what Spring AI does for them!
