package edu.utem.ftmk.masakgramprompt.dto;

public class HallucinationByCombination {

    private String modelName;
    private String techniqueName;
    private long totalRuns;
    private long successful;
    private long failed;
    private long totalIngredients;
    private long hallucinated;
    private long correct;
    private double hallucinationRate;

    public HallucinationByCombination() {}

    public String getModelName() { return modelName; }
    public void setModelName(String modelName) { this.modelName = modelName; }

    public String getTechniqueName() { return techniqueName; }
    public void setTechniqueName(String techniqueName) { this.techniqueName = techniqueName; }

    public long getTotalRuns() { return totalRuns; }
    public void setTotalRuns(long totalRuns) { this.totalRuns = totalRuns; }

    public long getSuccessful() { return successful; }
    public void setSuccessful(long successful) { this.successful = successful; }

    public long getFailed() { return failed; }
    public void setFailed(long failed) { this.failed = failed; }

    public long getTotalIngredients() { return totalIngredients; }
    public void setTotalIngredients(long totalIngredients) { this.totalIngredients = totalIngredients; }

    public long getHallucinated() { return hallucinated; }
    public void setHallucinated(long hallucinated) { this.hallucinated = hallucinated; }

    public long getCorrect() { return correct; }
    public void setCorrect(long correct) { this.correct = correct; }

    public double getHallucinationRate() { return hallucinationRate; }
    public void setHallucinationRate(double hallucinationRate) { this.hallucinationRate = hallucinationRate; }
}