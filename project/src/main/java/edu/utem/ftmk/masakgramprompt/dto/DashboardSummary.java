package edu.utem.ftmk.masakgramprompt.dto;

public class DashboardSummary {

    private long totalExperiments;
    private long completed;
    private long failed;
    private long running;
    private double completionRate;
    private long totalReels;
    private long totalGroundTruthIngredients;
    private long totalModelIngredients;
    private long jsonValidCount;
    private long jsonInvalidCount;
    private double jsonValidRate;
    private long hallucinatedCount;
    private long correctCount;
    private long uncheckedCount;
    private long transcriptsTotal;
    private long transcriptsProcessed;

    public DashboardSummary() {}

    public long getTotalExperiments() { return totalExperiments; }
    public void setTotalExperiments(long totalExperiments) { this.totalExperiments = totalExperiments; }

    public long getCompleted() { return completed; }
    public void setCompleted(long completed) { this.completed = completed; }

    public long getFailed() { return failed; }
    public void setFailed(long failed) { this.failed = failed; }

    public long getRunning() { return running; }
    public void setRunning(long running) { this.running = running; }

    public double getCompletionRate() { return completionRate; }
    public void setCompletionRate(double completionRate) { this.completionRate = completionRate; }

    public long getTotalReels() { return totalReels; }
    public void setTotalReels(long totalReels) { this.totalReels = totalReels; }

    public long getTotalGroundTruthIngredients() { return totalGroundTruthIngredients; }
    public void setTotalGroundTruthIngredients(long totalGroundTruthIngredients) { this.totalGroundTruthIngredients = totalGroundTruthIngredients; }

    public long getTotalModelIngredients() { return totalModelIngredients; }
    public void setTotalModelIngredients(long totalModelIngredients) { this.totalModelIngredients = totalModelIngredients; }

    public long getJsonValidCount() { return jsonValidCount; }
    public void setJsonValidCount(long jsonValidCount) { this.jsonValidCount = jsonValidCount; }

    public long getJsonInvalidCount() { return jsonInvalidCount; }
    public void setJsonInvalidCount(long jsonInvalidCount) { this.jsonInvalidCount = jsonInvalidCount; }

    public double getJsonValidRate() { return jsonValidRate; }
    public void setJsonValidRate(double jsonValidRate) { this.jsonValidRate = jsonValidRate; }

    public long getHallucinatedCount() { return hallucinatedCount; }
    public void setHallucinatedCount(long hallucinatedCount) { this.hallucinatedCount = hallucinatedCount; }

    public long getCorrectCount() { return correctCount; }
    public void setCorrectCount(long correctCount) { this.correctCount = correctCount; }

    public long getUncheckedCount() { return uncheckedCount; }
    public void setUncheckedCount(long uncheckedCount) { this.uncheckedCount = uncheckedCount; }

    public long getTranscriptsTotal() { return transcriptsTotal; }
    public void setTranscriptsTotal(long transcriptsTotal) { this.transcriptsTotal = transcriptsTotal; }

    public long getTranscriptsProcessed() { return transcriptsProcessed; }
    public void setTranscriptsProcessed(long transcriptsProcessed) { this.transcriptsProcessed = transcriptsProcessed; }
}
