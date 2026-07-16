package edu.utem.ftmk.masakgramprompt.dto;

public class PerformanceMatrixRow {

    private String modelName;
    private String techniqueName;
    private long experimentCount;
    private long completedCount;
    private long failedCount;
    private long jsonValidCount;
    private double jsonValidRate;
    private long hallucinatedCount;

    public PerformanceMatrixRow() {}

    public String getModelName() { return modelName; }
    public void setModelName(String modelName) { this.modelName = modelName; }

    public String getTechniqueName() { return techniqueName; }
    public void setTechniqueName(String techniqueName) { this.techniqueName = techniqueName; }

    public long getExperimentCount() { return experimentCount; }
    public void setExperimentCount(long experimentCount) { this.experimentCount = experimentCount; }

    public long getCompletedCount() { return completedCount; }
    public void setCompletedCount(long completedCount) { this.completedCount = completedCount; }

    public long getFailedCount() { return failedCount; }
    public void setFailedCount(long failedCount) { this.failedCount = failedCount; }

    public long getJsonValidCount() { return jsonValidCount; }
    public void setJsonValidCount(long jsonValidCount) { this.jsonValidCount = jsonValidCount; }

    public double getJsonValidRate() { return jsonValidRate; }
    public void setJsonValidRate(double jsonValidRate) { this.jsonValidRate = jsonValidRate; }

    public long getHallucinatedCount() { return hallucinatedCount; }
    public void setHallucinatedCount(long hallucinatedCount) { this.hallucinatedCount = hallucinatedCount; }
}
