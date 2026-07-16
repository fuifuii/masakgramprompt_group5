package edu.utem.ftmk.masakgramprompt.model;

import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.persistence.*;
import java.time.LocalDateTime;
import java.util.List;

@Entity
@Table(name = "nutrition_result")
public class NutritionResult {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "result_id")
    private int resultId;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "experiment_id", nullable = false)
    private Experiment experiment;

    @JsonIgnore
    @OneToMany(mappedBy = "nutritionResult", fetch = FetchType.LAZY)
    private List<IngredientResult> ingredientResults;

    @Column(name = "recipe_name", length = 200)
    private String recipeName;

    @Column(name = "servings_estimated")
    private Integer servingsEstimated;

    @Column(name = "serving_calories")
    private Double servingCalories;

    @Column(name = "serving_total_fat_g")
    private Double servingTotalFatG;

    @Column(name = "serving_saturated_fat_g")
    private Double servingSaturatedFatG;

    @Column(name = "serving_cholesterol_mg")
    private Double servingCholesterolMg;

    @Column(name = "serving_sodium_mg")
    private Double servingSodiumMg;

    @Column(name = "serving_carbohydrate_g")
    private Double servingCarbohydrateG;

    @Column(name = "serving_fiber_g")
    private Double servingFiberG;

    @Column(name = "serving_sugars_g")
    private Double servingSugarsG;

    @Column(name = "serving_protein_g")
    private Double servingProteinG;

    @Column(name = "serving_vitamin_d_mcg")
    private Double servingVitaminDMcg;

    @Column(name = "serving_calcium_mg")
    private Double servingCalciumMg;

    @Column(name = "serving_iron_mg")
    private Double servingIronMg;

    @Column(name = "serving_potassium_mg")
    private Double servingPotassiumMg;

    @Column(name = "total_calories")
    private Double totalCalories;

    @Column(name = "total_fat_g")
    private Double totalFatG;

    @Column(name = "total_saturated_fat_g")
    private Double totalSaturatedFatG;

    @Column(name = "total_cholesterol_mg")
    private Double totalCholesterolMg;

    @Column(name = "total_sodium_mg")
    private Double totalSodiumMg;

    @Column(name = "total_carbohydrate_g")
    private Double totalCarbohydrateG;

    @Column(name = "total_fiber_g")
    private Double totalFiberG;

    @Column(name = "total_sugars_g")
    private Double totalSugarsG;

    @Column(name = "total_protein_g")
    private Double totalProteinG;

    @Column(name = "total_vitamin_d_mcg")
    private Double totalVitaminDMcg;

    @Column(name = "total_calcium_mg")
    private Double totalCalciumMg;

    @Column(name = "total_iron_mg")
    private Double totalIronMg;

    @Column(name = "total_potassium_mg")
    private Double totalPotassiumMg;

    @Column(name = "raw_json_output", columnDefinition = "TEXT")
    private String rawJsonOutput;

    @Column(name = "json_valid")
    private Boolean jsonValid;

    @Column(name = "created_at")
    private LocalDateTime createdAt;

    public NutritionResult() {}

    public List<IngredientResult> getIngredientResults() { return ingredientResults; }
    public void setIngredientResults(List<IngredientResult> ingredientResults) { this.ingredientResults = ingredientResults; }


    // Getters and Setters
    public int getResultId() { return resultId; }
    public void setResultId(int resultId) { this.resultId = resultId; }

    public Experiment getExperiment() { return experiment; }
    public void setExperiment(Experiment experiment) { this.experiment = experiment; }

    public String getRecipeName() { return recipeName; }
    public void setRecipeName(String recipeName) { this.recipeName = recipeName; }

    public Integer getServingsEstimated() { return servingsEstimated; }
    public void setServingsEstimated(Integer servingsEstimated) { this.servingsEstimated = servingsEstimated; }

    public Double getServingCalories() { return servingCalories; }
    public void setServingCalories(Double servingCalories) { this.servingCalories = servingCalories; }

    public Double getServingTotalFatG() { return servingTotalFatG; }
    public void setServingTotalFatG(Double servingTotalFatG) { this.servingTotalFatG = servingTotalFatG; }

    public Double getServingSaturatedFatG() { return servingSaturatedFatG; }
    public void setServingSaturatedFatG(Double servingSaturatedFatG) { this.servingSaturatedFatG = servingSaturatedFatG; }

    public Double getServingCholesterolMg() { return servingCholesterolMg; }
    public void setServingCholesterolMg(Double servingCholesterolMg) { this.servingCholesterolMg = servingCholesterolMg; }

    public Double getServingSodiumMg() { return servingSodiumMg; }
    public void setServingSodiumMg(Double servingSodiumMg) { this.servingSodiumMg = servingSodiumMg; }

    public Double getServingCarbohydrateG() { return servingCarbohydrateG; }
    public void setServingCarbohydrateG(Double servingCarbohydrateG) { this.servingCarbohydrateG = servingCarbohydrateG; }

    public Double getServingFiberG() { return servingFiberG; }
    public void setServingFiberG(Double servingFiberG) { this.servingFiberG = servingFiberG; }

    public Double getServingSugarsG() { return servingSugarsG; }
    public void setServingSugarsG(Double servingSugarsG) { this.servingSugarsG = servingSugarsG; }

    public Double getServingProteinG() { return servingProteinG; }
    public void setServingProteinG(Double servingProteinG) { this.servingProteinG = servingProteinG; }

    public Double getServingVitaminDMcg() { return servingVitaminDMcg; }
    public void setServingVitaminDMcg(Double servingVitaminDMcg) { this.servingVitaminDMcg = servingVitaminDMcg; }

    public Double getServingCalciumMg() { return servingCalciumMg; }
    public void setServingCalciumMg(Double servingCalciumMg) { this.servingCalciumMg = servingCalciumMg; }

    public Double getServingIronMg() { return servingIronMg; }
    public void setServingIronMg(Double servingIronMg) { this.servingIronMg = servingIronMg; }

    public Double getServingPotassiumMg() { return servingPotassiumMg; }
    public void setServingPotassiumMg(Double servingPotassiumMg) { this.servingPotassiumMg = servingPotassiumMg; }

    public Double getTotalCalories() { return totalCalories; }
    public void setTotalCalories(Double totalCalories) { this.totalCalories = totalCalories; }

    public Double getTotalFatG() { return totalFatG; }
    public void setTotalFatG(Double totalFatG) { this.totalFatG = totalFatG; }

    public Double getTotalSaturatedFatG() { return totalSaturatedFatG; }
    public void setTotalSaturatedFatG(Double totalSaturatedFatG) { this.totalSaturatedFatG = totalSaturatedFatG; }

    public Double getTotalCholesterolMg() { return totalCholesterolMg; }
    public void setTotalCholesterolMg(Double totalCholesterolMg) { this.totalCholesterolMg = totalCholesterolMg; }

    public Double getTotalSodiumMg() { return totalSodiumMg; }
    public void setTotalSodiumMg(Double totalSodiumMg) { this.totalSodiumMg = totalSodiumMg; }

    public Double getTotalCarbohydrateG() { return totalCarbohydrateG; }
    public void setTotalCarbohydrateG(Double totalCarbohydrateG) { this.totalCarbohydrateG = totalCarbohydrateG; }

    public Double getTotalFiberG() { return totalFiberG; }
    public void setTotalFiberG(Double totalFiberG) { this.totalFiberG = totalFiberG; }

    public Double getTotalSugarsG() { return totalSugarsG; }
    public void setTotalSugarsG(Double totalSugarsG) { this.totalSugarsG = totalSugarsG; }

    public Double getTotalProteinG() { return totalProteinG; }
    public void setTotalProteinG(Double totalProteinG) { this.totalProteinG = totalProteinG; }

    public Double getTotalVitaminDMcg() { return totalVitaminDMcg; }
    public void setTotalVitaminDMcg(Double totalVitaminDMcg) { this.totalVitaminDMcg = totalVitaminDMcg; }

    public Double getTotalCalciumMg() { return totalCalciumMg; }
    public void setTotalCalciumMg(Double totalCalciumMg) { this.totalCalciumMg = totalCalciumMg; }

    public Double getTotalIronMg() { return totalIronMg; }
    public void setTotalIronMg(Double totalIronMg) { this.totalIronMg = totalIronMg; }

    public Double getTotalPotassiumMg() { return totalPotassiumMg; }
    public void setTotalPotassiumMg(Double totalPotassiumMg) { this.totalPotassiumMg = totalPotassiumMg; }

    public String getRawJsonOutput() { return rawJsonOutput; }
    public void setRawJsonOutput(String rawJsonOutput) { this.rawJsonOutput = rawJsonOutput; }

    public Boolean getJsonValid() { return jsonValid; }
    public void setJsonValid(Boolean jsonValid) { this.jsonValid = jsonValid; }

    public LocalDateTime getCreatedAt() { return createdAt; }
    public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }
}