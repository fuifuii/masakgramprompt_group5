package edu.utem.ftmk.masakgramprompt.dto;

public class HallucinationByReel {

    private int reelNo;
    private String reelDescription;
    private long totalIngredients;
    private long hallucinated;
    private long correct;
    private long unchecked;
    private double hallucinationRate;

    public HallucinationByReel() {}

    public int getReelNo() { return reelNo; }
    public void setReelNo(int reelNo) { this.reelNo = reelNo; }

    public String getReelDescription() { return reelDescription; }
    public void setReelDescription(String reelDescription) { this.reelDescription = reelDescription; }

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
