package edu.utem.ftmk.masakgramprompt.model;

import jakarta.persistence.*;

@Entity
@Table(name = "ingredient_result")
public class IngredientResult {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "ingredient_id")
    private int ingredientId;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "result_id", nullable = false)
    private NutritionResult nutritionResult;

    @Column(name = "name_original", length = 200)
    private String nameOriginal;

    @Column(name = "name_en", length = 200)
    private String nameEn;

    @Column(name = "quantity_value")
    private Double quantityValue;

    @Column(name = "unit_original", length = 100)
    private String unitOriginal;

    @Column(name = "unit_en", length = 100)
    private String unitEn;

    @Column(name = "estimated_weight_g")
    private Double estimatedWeightG;

    @Column(name = "calories")
    private Double calories;

    @Column(name = "total_fat_g")
    private Double totalFatG;

    @Column(name = "saturated_fat_g")
    private Double saturatedFatG;

    @Column(name = "cholesterol_mg")
    private Double cholesterolMg;

    @Column(name = "sodium_mg")
    private Double sodiumMg;

    @Column(name = "total_carbohydrate_g")
    private Double totalCarbohydrateG;

    @Column(name = "dietary_fiber_g")
    private Double dietaryFiberG;

    @Column(name = "total_sugars_g")
    private Double totalSugarsG;

    @Column(name = "protein_g")
    private Double proteinG;

    @Column(name = "vitamin_d_mcg")
    private Double vitaminDMcg;

    @Column(name = "calcium_mg")
    private Double calciumMg;

    @Column(name = "iron_mg")
    private Double ironMg;

    @Column(name = "potassium_mg")
    private Double potassiumMg;

    @Column(name = "hallucination_flag")
    private Boolean hallucinationFlag;

    @Column(name = "language_mentioned", length = 50)
    private String languageMentioned;

    public IngredientResult() {}

    // Getters and Setters
    public int getIngredientId() { return ingredientId; }
    public void setIngredientId(int ingredientId) { this.ingredientId = ingredientId; }

    public NutritionResult getNutritionResult() { return nutritionResult; }
    public void setNutritionResult(NutritionResult nutritionResult) { this.nutritionResult = nutritionResult; }

    public String getNameOriginal() { return nameOriginal; }
    public void setNameOriginal(String nameOriginal) { this.nameOriginal = nameOriginal; }

    public String getNameEn() { return nameEn; }
    public void setNameEn(String nameEn) { this.nameEn = nameEn; }

    public Double getQuantityValue() { return quantityValue; }
    public void setQuantityValue(Double quantityValue) { this.quantityValue = quantityValue; }

    public String getUnitOriginal() { return unitOriginal; }
    public void setUnitOriginal(String unitOriginal) { this.unitOriginal = unitOriginal; }

    public String getUnitEn() { return unitEn; }
    public void setUnitEn(String unitEn) { this.unitEn = unitEn; }

    public Double getEstimatedWeightG() { return estimatedWeightG; }
    public void setEstimatedWeightG(Double estimatedWeightG) { this.estimatedWeightG = estimatedWeightG; }

    public Double getCalories() { return calories; }
    public void setCalories(Double calories) { this.calories = calories; }

    public Double getTotalFatG() { return totalFatG; }
    public void setTotalFatG(Double totalFatG) { this.totalFatG = totalFatG; }

    public Double getSaturatedFatG() { return saturatedFatG; }
    public void setSaturatedFatG(Double saturatedFatG) { this.saturatedFatG = saturatedFatG; }

    public Double getCholesterolMg() { return cholesterolMg; }
    public void setCholesterolMg(Double cholesterolMg) { this.cholesterolMg = cholesterolMg; }

    public Double getSodiumMg() { return sodiumMg; }
    public void setSodiumMg(Double sodiumMg) { this.sodiumMg = sodiumMg; }

    public Double getTotalCarbohydrateG() { return totalCarbohydrateG; }
    public void setTotalCarbohydrateG(Double totalCarbohydrateG) { this.totalCarbohydrateG = totalCarbohydrateG; }

    public Double getDietaryFiberG() { return dietaryFiberG; }
    public void setDietaryFiberG(Double dietaryFiberG) { this.dietaryFiberG = dietaryFiberG; }

    public Double getTotalSugarsG() { return totalSugarsG; }
    public void setTotalSugarsG(Double totalSugarsG) { this.totalSugarsG = totalSugarsG; }

    public Double getProteinG() { return proteinG; }
    public void setProteinG(Double proteinG) { this.proteinG = proteinG; }

    public Double getVitaminDMcg() { return vitaminDMcg; }
    public void setVitaminDMcg(Double vitaminDMcg) { this.vitaminDMcg = vitaminDMcg; }

    public Double getCalciumMg() { return calciumMg; }
    public void setCalciumMg(Double calciumMg) { this.calciumMg = calciumMg; }

    public Double getIronMg() { return ironMg; }
    public void setIronMg(Double ironMg) { this.ironMg = ironMg; }

    public Double getPotassiumMg() { return potassiumMg; }
    public void setPotassiumMg(Double potassiumMg) { this.potassiumMg = potassiumMg; }

    public Boolean getHallucinationFlag() { return hallucinationFlag; }
    public void setHallucinationFlag(Boolean hallucinationFlag) { this.hallucinationFlag = hallucinationFlag; }

    public String getLanguageMentioned() { return languageMentioned; }
    public void setLanguageMentioned(String languageMentioned) { this.languageMentioned = languageMentioned; }
}