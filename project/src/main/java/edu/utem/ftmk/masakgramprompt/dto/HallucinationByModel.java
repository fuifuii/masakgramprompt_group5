package edu.utem.ftmk.masakgramprompt.dto;

public class HallucinationByModel {

    private String modelName;
    private long totalIngredients;
    private long hallucinated;
    private long correct;
    private long unchecked;
    private double hallucinationRate;

    public HallucinationByModel() {}

    public String getModelName() { return modelName; }
    public void setModelName(String modelName) { this.modelName = modelName; }

    public long getTotalIngredients() { return totalIngredients; }
    public void setTotalIngredients(long totalIngredients) { this.totalIngredients = totalIngredients; }

    public long getHallucinated() { return hallucinated; }
    public void setHallucinated(long hallucinated) { this.hallucinated = hallucinated; }

    public long getCorrect() { return correct; }
    public void setCorrect(long correct) { this.correct = correct; }

    public long getUnchecked() { return unchecked; }
    public void setUnchecked(long unchecked) { this.unchecked = unchecked; }

    public double getHallucinationRate() { return hallucinationRate; }
    public void setHallucinationRate(double hallucinationRate) { this.hallucinationRate = hallucinationRate; }
}
