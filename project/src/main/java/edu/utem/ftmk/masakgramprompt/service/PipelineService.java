package edu.utem.ftmk.masakgramprompt.service;

import com.fasterxml.jackson.databind.ObjectMapper;
import edu.utem.ftmk.masakgramprompt.dto.TestRunResponse;
import org.springframework.core.io.ClassPathResource;
import org.springframework.stereotype.Service;

import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;

/**
 * PipelineService implements the three-stage MasakGramPrompt pipeline
 * described in Section 3 of the Project Specification:
 *
 *   Stage 1: transcript + prompt technique -> combined LLM input
 *   Stage 2: combined input -> LLM inference (nutritional analysis)
 *   Stage 3: LLM output -> structured JSON result
 *
 * PHASE 1 SCOPE: Stage 3's "stored in the MySQL database" step is
 * deliberately NOT implemented yet. This service only validates that the
 * output is parseable JSON and returns it to the caller. Persistence is
 * Phase 2, once this pipeline is confirmed working against a real model.
 */
@Service
public class PipelineService {

    private final LLMService llmService;
    private final PromptService promptService;
    private final ObjectMapper objectMapper;

    public PipelineService(LLMService llmService, PromptService promptService, ObjectMapper objectMapper) {
        this.llmService = llmService;
        this.promptService = promptService;
        this.objectMapper = objectMapper;
    }

    /**
     * Runs the full pipeline against the bundled sample transcript
     * (src/main/resources/transcripts/sample_transcript.txt) for one
     * model + one prompt technique, and returns the result along with
     * basic JSON-validity diagnostics.
     *
     * @param modelName Ollama model tag (use LLMService constants)
     * @param technique Which prompt engineering technique to apply
     * @return TestRunResponse containing the raw model output and validity info
     */
    public TestRunResponse runSingleTranscriptTest(String modelName, PromptService.Technique technique) {
        long start = System.currentTimeMillis();

        String transcript = loadSampleTranscript();

        // Stage 1: combine transcript with the chosen prompt technique
        String systemPrompt = promptService.loadSystemPrompt(technique);
        String userPrompt = promptService.loadUserPrompt(technique, transcript);

        // Stage 2: send to the LLM
        String rawResponse = llmService.prompt(modelName, systemPrompt, userPrompt);

        long elapsed = System.currentTimeMillis() - start;

        // Stage 3: attempt to parse as JSON (full schema validation against
        // the eleven-table database schema happens in Phase 2; this is just
        // a "is it even valid JSON" sanity check, since smaller 3-4B models
        // sometimes add stray prose despite instructions).
        TestRunResponse response = new TestRunResponse();
        response.setModelName(modelName);
        response.setTechnique(technique.name());
        response.setRawResponse(rawResponse);
        response.setElapsedMillis(elapsed);
        String cleaned = extractJsonBlock(rawResponse);
        response.setCleanedResponse(cleaned);

        try {
            objectMapper.readTree(cleaned);
            response.setValidJson(true);
        } catch (Exception e) {
            response.setValidJson(false);
            response.setParseError(e.getMessage());
        }

        return response;
    }
    
    /**
     * Runs the pipeline for one transcript file, one model, one technique.
     * Loads the transcript from classpath: transcripts/transcription_N.txt
     */
    public TestRunResponse runTranscriptionFile(int transcriptId, String modelName, PromptService.Technique technique) {
        long start = System.currentTimeMillis();

        String path = "transcripts/transcription_" + transcriptId + ".txt";
        ClassPathResource resource = new ClassPathResource(path);
        if (!resource.exists()) {
            throw new IllegalStateException("Transcript file not found: " + path);
        }

        String transcript;
        try (InputStream is = resource.getInputStream()) {
            transcript = new String(is.readAllBytes(), StandardCharsets.UTF_8);
        } catch (IOException e) {
            throw new IllegalStateException("Failed to read transcript: " + path, e);
        }

        String systemPrompt = promptService.loadSystemPrompt(technique);
        String userPrompt = promptService.loadUserPrompt(technique, transcript);
        String rawResponse = llmService.prompt(modelName, systemPrompt, userPrompt);

        long elapsed = System.currentTimeMillis() - start;

        TestRunResponse response = new TestRunResponse();
        response.setModelName(modelName);
        response.setTechnique(technique.name());
        response.setRawResponse(rawResponse);
        response.setElapsedMillis(elapsed);
        String cleaned = extractJsonBlock(rawResponse);
        response.setCleanedResponse(cleaned);

        try {
            objectMapper.readTree(cleaned);
            response.setValidJson(true);
        } catch (Exception e) {
            response.setValidJson(false);
            response.setParseError(e.getMessage());
        }

        return response;
    }

    /**
     * Smaller LLMs sometimes wrap JSON in markdown code fences (```json ... ```)
     * despite being told not to. This strips that wrapping before parsing,
     * so a model isn't unfairly marked "invalid JSON" for a cosmetic issue.
     * The rawResponse field still preserves exactly what the model returned.
     */
    private String extractJsonBlock(String text) {
        String trimmed = text.trim();
        if (trimmed.startsWith("```")) {
            int firstNewline = trimmed.indexOf('\n');
            int lastFence = trimmed.lastIndexOf("```");
            if (firstNewline != -1 && lastFence > firstNewline) {
                return trimmed.substring(firstNewline + 1, lastFence).trim();
            }
        }
        return trimmed;
    }

    private String loadSampleTranscript() {
        String path = "transcripts/sample_transcript.txt";
        ClassPathResource resource = new ClassPathResource(path);
        if (!resource.exists()) {
            throw new IllegalStateException("Sample transcript not found on classpath: " + path);
        }
        try (InputStream is = resource.getInputStream()) {
            return new String(is.readAllBytes(), StandardCharsets.UTF_8);
        } catch (IOException e) {
            throw new IllegalStateException("Failed to read sample transcript: " + path, e);
        }
    }
}
