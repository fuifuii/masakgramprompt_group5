package edu.utem.ftmk.masakgramprompt.dto;

import java.util.List;

public class HallucinationReport {

    private long totalModelIngredients;
    private long hallucinated;
    private long correct;
    private long unchecked;
    private double hallucinationRate;
    private List<HallucinationByModel> byModel;
    private List<HallucinationByReel> byReel;
    private List<HallucinationByCombination> byCombination;

    public HallucinationReport() {}

    public long getTotalModelIngredients() { return totalModelIngredients; }
    public void setTotalModelIngredients(long totalModelIngredients) { this.totalModelIngredients = totalModelIngredients; }

    public long getHallucinated() { return hallucinated; }
    public void setHallucinated(long hallucinated) { this.hallucinated = hallucinated; }

    public long getCorrect() { return correct; }
    public void setCorrect(long correct) { this.correct = correct; }

    public long getUnchecked() { return unchecked; }
    public void setUnchecked(long unchecked) { this.unchecked = unchecked; }

    public double getHallucinationRate() { return hallucinationRate; }
    public void setHallucinationRate(double hallucinationRate) { this.hallucinationRate = hallucinationRate; }

    public List<HallucinationByModel> getByModel() { return byModel; }
    public void setByModel(List<HallucinationByModel> byModel) { this.byModel = byModel; }

    public List<HallucinationByReel> getByReel() { return byReel; }
    public void setByReel(List<HallucinationByReel> byReel) { this.byReel = byReel; }

    public List<HallucinationByCombination> getByCombination() { return byCombination; }
    public void setByCombination(List<HallucinationByCombination> byCombination) { this.byCombination = byCombination; }
}
