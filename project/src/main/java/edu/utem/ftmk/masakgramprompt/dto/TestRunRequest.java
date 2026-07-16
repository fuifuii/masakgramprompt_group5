package edu.utem.ftmk.masakgramprompt.dto;

/**
 * Request body for POST /api/test-run (Phase 1 manual pipeline test).
 *
 * Example JSON body:
 * {
 *   "modelName": "aisingapore/Gemma-SEA-LION-v4-4B-VL",
 *   "technique": "ZERO_SHOT"
 * }
 *
 * The transcript is NOT included here for the Phase 1 endpoint — it always
 * uses the bundled sample transcript at
 * src/main/resources/transcripts/sample_transcript.txt so the test is
 * reproducible. Phase 2 will accept transcripts from the database instead.
 */
public class TestRunRequest {

    private String modelName;
    private String technique;

    public TestRunRequest() {
    }

    public TestRunRequest(String modelName, String technique) {
        this.modelName = modelName;
        this.technique = technique;
    }

    public String getModelName() {
        return modelName;
    }

    public void setModelName(String modelName) {
        this.modelName = modelName;
    }

    public String getTechnique() {
        return technique;
    }

    public void setTechnique(String technique) {
        this.technique = technique;
    }
}
