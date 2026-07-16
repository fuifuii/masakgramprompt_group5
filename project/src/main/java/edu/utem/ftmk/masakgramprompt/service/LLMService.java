package edu.utem.ftmk.masakgramprompt.service;

import dev.langchain4j.model.chat.ChatModel;
import dev.langchain4j.model.ollama.OllamaChatModel;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.time.Duration;

/**
 * LLMService provides a reusable interface for sending prompts to locally
 * hosted Large Language Models (LLMs) via Ollama.
 *
 * Ollama runs as a background server on the developer's machine and exposes
 * a REST API on localhost:11434 by default. This class uses LangChain4j's
 * OllamaChatModel to communicate with that server.
 *
 * UPDATED per MEMORANDUM 01 (18 June 2026):
 * The original 7-8B model lineup was replaced with a 3-4B parameter lineup
 * that runs comfortably on medium-specification, CPU-only machines. The
 * lineup grew from four to five models, adding a Southeast Asian regional
 * model (SEA-LION) to compare general multilingual capability against
 * regional adaptation on code-switched Malay.
 *
 * Model name constants (use these, never hardcode model strings elsewhere):
 * - LLAMA    : Llama 3.2 3B          - General-purpose multilingual baseline
 * - PHI      : Phi-4-mini 3.8B       - Efficient inference (was MISTRAL)
 * - QWEN     : Qwen 2.5 3B           - General multilingual, code-switching
 * - SEALION  : Gemma-SEA-LION v4 4B  - Southeast Asian regional, strong Malay
 * - MEDGEMMA : MedGemma 4B           - Biomedical/nutritional (was OPENBIOLLM)
 *
 * This class is registered as a Spring bean (@Service) so it can be
 * injected into controllers and other services rather than instantiated
 * manually.
 */
@Service
public class LLMService {

	public static final String LLAMA    = "llama3.2";
	public static final String PHI      = "phi4-mini";
	public static final String QWEN     = "qwen2.5:3B";
	public static final String SEALION  = "aisingapore/Gemma-SEA-LION-v4-4B-VL";
	public static final String MEDGEMMA = "medgemma:4b";
	
    private final String ollamaBaseUrl;
    private final long timeoutMinutes;

    
    
    /**
     * Values are read from application.properties so the Ollama host/port
     * and timeout can be changed without touching code (useful if a
     * teammate runs Ollama on a different machine on the LAN, per the
     * group's "Ollama and MySQL split across separate laptops" setup).
     */
    public LLMService(
            @Value("${ollama.base-url:http://localhost:11434}") String ollamaBaseUrl,
            @Value("${ollama.timeout-minutes:5}") long timeoutMinutes) {
        this.ollamaBaseUrl = ollamaBaseUrl;
        this.timeoutMinutes = timeoutMinutes;
    }

    /**
     * Builds a ChatModel instance connected to the specified Ollama model.
     *
     * @param modelName The Ollama model tag (use the constants above)
     * @return A ChatModel ready to accept prompts
     */
    public ChatModel buildModel(String modelName) {
        return OllamaChatModel.builder()
                .baseUrl(ollamaBaseUrl)
                .modelName(modelName)
                .timeout(Duration.ofMinutes(30))
                //.maxRetries(0) = a single attempt, no automatic retry on
                // failure/timeout. LangChain4j's default retry behavior
                // re-attempts a timed-out call up to 2 extra times, which
                // on slow CPU inference means a single slow model can take
                // 3x the configured timeout before an error is ever
                // returned to the caller (this is what caused the
                // "15 minute hang" - three 5-minute timeouts in a row).
                .maxRetries(0)
                .numCtx(8192)
                .logRequests(true)
                .logResponses(true)
                .build();
    }

    /**
     * Sends a system prompt + user prompt pair to the specified LLM and
     * returns the raw text response.
     *
     * Prompt engineering techniques in this project always use a
     * system/user pair (see Section 5 of the Project Specification), so
     * this overload is the one most callers should use.
     *
     * @param modelName    The Ollama model tag (use the constants above)
     * @param systemPrompt The system prompt text (role, rules, technique instructions)
     * @param userPrompt   The user prompt text (transcript + JSON scaffold)
     * @return The model's raw response as a plain string
     */
    public String prompt(String modelName, String systemPrompt, String userPrompt) {
        ChatModel model = buildModel(modelName);
        // LangChain4j's simple ChatModel.chat(String) only accepts a single
        // user-role message. To send a system + user pair we concatenate
        // them with a clear separator; Phase 2 can switch to a proper
        // ChatMessage list (SystemMessage + UserMessage) if finer control
        // over roles is needed.
        String combinedPrompt = systemPrompt + "\n\n" + userPrompt;
        return model.chat(combinedPrompt);
    }

    /**
     * Sends a single combined prompt (already containing both role
     * instructions and content) to the specified LLM. Kept for
     * compatibility with the simpler single-string usage from
     * LLMServiceTest.java in the standalone setup-verification project.
     *
     * @param modelName  The Ollama model tag (use the constants above)
     * @param userPrompt The full prompt text to send to the model
     * @return The model's response as a plain string
     */
    public String prompt(String modelName, String userPrompt) {
        ChatModel model = buildModel(modelName);
        return model.chat(userPrompt);
    }
}
