package edu.utem.ftmk.masakgramprompt.dto;

/**
 * Response body for POST /api/test-run.
 *
 * rawResponse always holds exactly what the model returned (even if it is
 * not valid JSON, e.g. the model added prose despite instructions not to).
 * isValidJson and parseError help diagnose that without crashing the
 * endpoint — useful while testing different models/techniques, since
 * smaller models are more likely to violate the "JSON only" instruction.
 */
public class TestRunResponse {

    private String modelName;
    private String technique;
    private boolean isValidJson;
    private String parseError;
    private String rawResponse;
    private String cleanedResponse;
    private long elapsedMillis;

    public TestRunResponse() {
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

    public boolean isValidJson() {
        return isValidJson;
    }

    public void setValidJson(boolean validJson) {
        isValidJson = validJson;
    }

    public String getParseError() {
        return parseError;
    }

    public void setParseError(String parseError) {
        this.parseError = parseError;
    }

    public String getRawResponse() {
        return rawResponse;
    }

    public void setRawResponse(String rawResponse) {
        this.rawResponse = rawResponse;
    }

    public String getCleanedResponse() {
        return cleanedResponse;
    }

    public void setCleanedResponse(String cleanedResponse) {
        this.cleanedResponse = cleanedResponse;
    }

    public long getElapsedMillis() {
        return elapsedMillis;
    }

    public void setElapsedMillis(long elapsedMillis) {
        this.elapsedMillis = elapsedMillis;
    }
}
