package edu.utem.ftmk.masakgramprompt.service;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import edu.utem.ftmk.masakgramprompt.model.Experiment;
import edu.utem.ftmk.masakgramprompt.model.IngredientResult;
import edu.utem.ftmk.masakgramprompt.model.NutritionResult;
import edu.utem.ftmk.masakgramprompt.repository.IngredientResultRepository;
import edu.utem.ftmk.masakgramprompt.repository.NutritionResultRepository;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Service
public class ResultParserService {

    private final ObjectMapper objectMapper;
    private final NutritionResultRepository nutritionResultRepository;
    private final IngredientResultRepository ingredientResultRepository;

    public ResultParserService(ObjectMapper objectMapper,
                               NutritionResultRepository nutritionResultRepository,
                               IngredientResultRepository ingredientResultRepository) {
        this.objectMapper = objectMapper;
        this.nutritionResultRepository = nutritionResultRepository;
        this.ingredientResultRepository = ingredientResultRepository;
    }

    /**
     * Parses the raw LLM JSON response and saves to nutrition_result
     * and ingredient_result tables.
     */
    public void parseAndSave(String rawJson, String cleanedJson, 
                             boolean isValidJson, Experiment experiment) {
        NutritionResult result = new NutritionResult();
        result.setExperiment(experiment);
        result.setRawJsonOutput(rawJson);
        result.setJsonValid(isValidJson);
        result.setCreatedAt(LocalDateTime.now());

        if (isValidJson) {
            try {
                JsonNode root = objectMapper.readTree(cleanedJson);

                result.setRecipeName(getText(root, "recipe_name"));
                result.setServingsEstimated(getInt(root, "servings_estimated"));

                // amount_per_serving
                JsonNode serving = root.path("amount_per_serving");
                result.setServingCalories(getDouble(serving, "calories"));
                result.setServingTotalFatG(getDouble(serving, "total_fat_g"));
                result.setServingSaturatedFatG(getDouble(serving, "saturated_fat_g"));
                result.setServingCholesterolMg(getDouble(serving, "cholesterol_mg"));
                result.setServingSodiumMg(getDouble(serving, "sodium_mg"));
                result.setServingCarbohydrateG(getDouble(serving, "total_carbohydrate_g"));
                result.setServingFiberG(getDouble(serving, "dietary_fiber_g"));
                result.setServingSugarsG(getDouble(serving, "total_sugars_g"));
                result.setServingProteinG(getDouble(serving, "protein_g"));
                result.setServingVitaminDMcg(getDouble(serving, "vitamin_d_mcg"));
                result.setServingCalciumMg(getDouble(serving, "calcium_mg"));
                result.setServingIronMg(getDouble(serving, "iron_mg"));
                result.setServingPotassiumMg(getDouble(serving, "potassium_mg"));

                // nutrition_total
                JsonNode total = root.path("nutrition_total");
                result.setTotalCalories(getDouble(total, "calories"));
                result.setTotalFatG(getDouble(total, "total_fat_g"));
                result.setTotalSaturatedFatG(getDouble(total, "saturated_fat_g"));
                result.setTotalCholesterolMg(getDouble(total, "cholesterol_mg"));
                result.setTotalSodiumMg(getDouble(total, "sodium_mg"));
                result.setTotalCarbohydrateG(getDouble(total, "total_carbohydrate_g"));
                result.setTotalFiberG(getDouble(total, "dietary_fiber_g"));
                result.setTotalSugarsG(getDouble(total, "total_sugars_g"));
                result.setTotalProteinG(getDouble(total, "protein_g"));
                result.setTotalVitaminDMcg(getDouble(total, "vitamin_d_mcg"));
                result.setTotalCalciumMg(getDouble(total, "calcium_mg"));
                result.setTotalIronMg(getDouble(total, "iron_mg"));
                result.setTotalPotassiumMg(getDouble(total, "potassium_mg"));

                // Save nutrition_result first to get result_id
                NutritionResult saved = nutritionResultRepository.save(result);

                // ingredients
                JsonNode ingredients = root.path("ingredients");
                if (ingredients.isArray()) {
                    List<IngredientResult> ingredientList = new ArrayList<>();
                    for (JsonNode ing : ingredients) {
                        IngredientResult ir = new IngredientResult();
                        ir.setNutritionResult(saved);
                        ir.setNameOriginal(getText(ing, "ingredient_name_original"));
                        ir.setNameEn(getText(ing, "ingredient_name_en"));
                        ir.setQuantityValue(getDouble(ing, "quantity_value"));
                        ir.setUnitOriginal(getText(ing, "quantity_unit_original"));
                        ir.setUnitEn(getText(ing, "quantity_unit_en"));
                        ir.setEstimatedWeightG(getDouble(ing, "estimated_weight_g"));
                        ir.setCalories(getDouble(ing, "calories"));
                        ir.setTotalFatG(getDouble(ing, "total_fat_g"));
                        ir.setSaturatedFatG(getDouble(ing, "saturated_fat_g"));
                        ir.setCholesterolMg(getDouble(ing, "cholesterol_mg"));
                        ir.setSodiumMg(getDouble(ing, "sodium_mg"));
                        ir.setTotalCarbohydrateG(getDouble(ing, "total_carbohydrate_g"));
                        ir.setDietaryFiberG(getDouble(ing, "dietary_fiber_g"));
                        ir.setTotalSugarsG(getDouble(ing, "total_sugars_g"));
                        ir.setProteinG(getDouble(ing, "protein_g"));
                        ir.setVitaminDMcg(getDouble(ing, "vitamin_d_mcg"));
                        ir.setCalciumMg(getDouble(ing, "calcium_mg"));
                        ir.setIronMg(getDouble(ing, "iron_mg"));
                        ir.setPotassiumMg(getDouble(ing, "potassium_mg"));
                        ir.setLanguageMentioned(getText(ing, "ingredient_language"));
                        ingredientList.add(ir);
                    }
                    ingredientResultRepository.saveAll(ingredientList);
                }

            } catch (Exception e) {
                System.err.println("Parse error for experiment "
                    + experiment.getExperimentId() + ": " + e.getMessage());
                nutritionResultRepository.save(result);
            }
        } else {
            // Invalid JSON — save with nulls, just preserve raw output
            nutritionResultRepository.save(result);
        }
    }

    private String getText(JsonNode node, String field) {
        JsonNode n = node.path(field);
        return n.isMissingNode() || n.isNull() ? null : n.asText();
    }

    private Double getDouble(JsonNode node, String field) {
        JsonNode n = node.path(field);
        return n.isMissingNode() || n.isNull() ? null : n.asDouble();
    }

    private Integer getInt(JsonNode node, String field) {
        JsonNode n = node.path(field);
        return n.isMissingNode() || n.isNull() ? null : n.asInt();
    }
}