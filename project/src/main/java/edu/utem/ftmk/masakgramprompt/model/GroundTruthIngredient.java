package edu.utem.ftmk.masakgramprompt.model;

import jakarta.persistence.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "ground_truth_ingredient")
public class GroundTruthIngredient {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "gt_ingredient_id")
    private int gtIngredientId;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "gt_reel_id", nullable = false)
    private GroundTruthReel groundTruthReel;

    @Column(name = "name_original", nullable = false, length = 200)
    private String nameOriginal;

    @Column(name = "language_mentioned", nullable = false, length = 25)
    private String languageMentioned;

    @Column(name = "name_en", length = 200)
    private String nameEn;

    @Column(name = "quantity_expression", length = 200)
    private String quantityExpression;

    @Column(name = "quantity_category", length = 50)
    private String quantityCategory;

    @Column(name = "quantity_unit_culinary", length = 100)
    private String quantityUnitCulinary;

    @Column(name = "quantity_value_culinary")
    private Double quantityValueCulinary;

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

    @Column(name = "annotation_layer", nullable = false, length = 10)
    private String annotationLayer;

    @Column(name = "annotator_matric", nullable = false, length = 20)
    private String annotatorMatric;

    @Column(name = "annotator_name", nullable = false, length = 100)
    private String annotatorName;

    @Column(name = "annotated_at")
    private LocalDateTime annotatedAt;

    public GroundTruthIngredient() {}

    public int getGtIngredientId() { return gtIngredientId; }
    public void setGtIngredientId(int gtIngredientId) { this.gtIngredientId = gtIngredientId; }

    public GroundTruthReel getGroundTruthReel() { return groundTruthReel; }
    public void setGroundTruthReel(GroundTruthReel groundTruthReel) { this.groundTruthReel = groundTruthReel; }

    public String getNameOriginal() { return nameOriginal; }
    public void setNameOriginal(String nameOriginal) { this.nameOriginal = nameOriginal; }

    public String getLanguageMentioned() { return languageMentioned; }
    public void setLanguageMentioned(String languageMentioned) { this.languageMentioned = languageMentioned; }

    public String getNameEn() { return nameEn; }
    public void setNameEn(String nameEn) { this.nameEn = nameEn; }

    public String getQuantityExpression() { return quantityExpression; }
    public void setQuantityExpression(String quantityExpression) { this.quantityExpression = quantityExpression; }

    public String getQuantityCategory() { return quantityCategory; }
    public void setQuantityCategory(String quantityCategory) { this.quantityCategory = quantityCategory; }

    public String getQuantityUnitCulinary() { return quantityUnitCulinary; }
    public void setQuantityUnitCulinary(String quantityUnitCulinary) { this.quantityUnitCulinary = quantityUnitCulinary; }

    public Double getQuantityValueCulinary() { return quantityValueCulinary; }
    public void setQuantityValueCulinary(Double quantityValueCulinary) { this.quantityValueCulinary = quantityValueCulinary; }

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

    public String getAnnotationLayer() { return annotationLayer; }
    public void setAnnotationLayer(String annotationLayer) { this.annotationLayer = annotationLayer; }

    public String getAnnotatorMatric() { return annotatorMatric; }
    public void setAnnotatorMatric(String annotatorMatric) { this.annotatorMatric = annotatorMatric; }

    public String getAnnotatorName() { return annotatorName; }
    public void setAnnotatorName(String annotatorName) { this.annotatorName = annotatorName; }

    public LocalDateTime getAnnotatedAt() { return annotatedAt; }
    public void setAnnotatedAt(LocalDateTime annotatedAt) { this.annotatedAt = annotatedAt; }
}
