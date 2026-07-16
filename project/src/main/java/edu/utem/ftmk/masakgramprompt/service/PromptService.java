package edu.utem.ftmk.masakgramprompt.service;

import org.springframework.core.io.ClassPathResource;
import org.springframework.stereotype.Service;

import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;

/**
 * PromptService loads the eight prompt technique files (system + user pairs
 * for zero-shot, few-shot, chain-of-thought, and structured output) and
 * performs the {{TRANSCRIPT}} runtime substitution described in Section 5
 * of the Project Specification.
 *
 * Files are expected on the classpath under src/main/resources/prompts/,
 * named exactly as specified:
 *   zero_shot_system.txt          zero_shot_user.txt
 *   few_shot_system.txt           few_shot_user.txt
 *   chain_of_thought_system.txt   chain_of_thought_user.txt
 *   structured_output_system.txt  structured_output_user.txt
 *
 * Only zero-shot is confirmed present as of Phase 1. The other three
 * techniques will throw a clear error if requested before their files are
 * added by the teammate responsible for prompt design.
 */
@Service
public class PromptService {

    /**
     * The four prompt engineering techniques used in this project.
     * Enum name (lowercased, used as-is) maps directly to the file prefix,
     * e.g. ZERO_SHOT -> "zero_shot_system.txt" / "zero_shot_user.txt".
     */
    public enum Technique {
        ZERO_SHOT("zero_shot"),
        FEW_SHOT("few_shot"),
        CHAIN_OF_THOUGHT("chain_of_thought"),
        STRUCTURED_OUTPUT("structured_output");

        private final String filePrefix;

        Technique(String filePrefix) {
            this.filePrefix = filePrefix;
        }

        public String getFilePrefix() {
            return filePrefix;
        }
    }

    private static final String PROMPTS_FOLDER = "prompts";
    private static final String TRANSCRIPT_PLACEHOLDER = "{{TRANSCRIPT}}";

    /**
     * Loads the raw system prompt text for the given technique. The system
     * prompt does not contain {{TRANSCRIPT}}, so it is returned as-is.
     */
    public String loadSystemPrompt(Technique technique) {
        return readClasspathFile(PROMPTS_FOLDER + "/" + technique.getFilePrefix() + "_system.txt");
    }

    /**
     * Loads the user prompt template for the given technique and substitutes
     * {{TRANSCRIPT}} with the actual transcript text.
     *
     * @param technique  Which of the four prompt techniques to load
     * @param transcript The raw cooking-video transcript text
     * @return The user prompt with the transcript substituted in
     */
    public String loadUserPrompt(Technique technique, String transcript) {
        String template = readClasspathFile(PROMPTS_FOLDER + "/" + technique.getFilePrefix() + "_user.txt");

        if (!template.contains(TRANSCRIPT_PLACEHOLDER)) {
            throw new IllegalStateException(
                    "Prompt file for " + technique + " does not contain the "
                            + TRANSCRIPT_PLACEHOLDER + " placeholder. Check the file content.");
        }

        return template.replace(TRANSCRIPT_PLACEHOLDER, transcript);
    }

    private String readClasspathFile(String relativePath) {
        ClassPathResource resource = new ClassPathResource(relativePath);
        if (!resource.exists()) {
            throw new IllegalStateException(
                    "Prompt file not found on classpath: " + relativePath
                            + ". Make sure it is placed under src/main/resources/" + PROMPTS_FOLDER + "/");
        }
        try (InputStream is = resource.getInputStream()) {
            return new String(is.readAllBytes(), StandardCharsets.UTF_8);
        } catch (IOException e) {
            throw new IllegalStateException("Failed to read prompt file: " + relativePath, e);
        }
    }
}
