package edu.utem.ftmk.masakgramprompt.service;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import edu.utem.ftmk.masakgramprompt.model.IngredientResult;
import edu.utem.ftmk.masakgramprompt.model.NutritionResult;
import edu.utem.ftmk.masakgramprompt.repository.IngredientResultRepository;
import edu.utem.ftmk.masakgramprompt.repository.NutritionResultRepository;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;

@Service
public class DataRepairService {

    private final NutritionResultRepository nutritionResultRepository;
    private final IngredientResultRepository ingredientResultRepository;
    private final ObjectMapper objectMapper;

    public DataRepairService(NutritionResultRepository nutritionResultRepository,
                             IngredientResultRepository ingredientResultRepository,
                             ObjectMapper objectMapper) {
        this.nutritionResultRepository = nutritionResultRepository;
        this.ingredientResultRepository = ingredientResultRepository;
        this.objectMapper = objectMapper;
    }

    public int repairNullNutritionData() {
        List<NutritionResult> nullResults = nutritionResultRepository.findValidJsonWithNullData();
        int count = 0;
        for (NutritionResult nr : nullResults) {
            if (repairOne(nr)) {
                count++;
            }
        }
        return count;
    }

    private boolean repairOne(NutritionResult nr) {
        String rawJson = nr.getRawJsonOutput();
        if (rawJson == null) return false;

        String cleaned = extractJsonBlock(rawJson);
        try {
            JsonNode root = objectMapper.readTree(cleaned);

            nr.setRecipeName(getText(root, "recipe_name"));
            nr.setServingsEstimated(getInt(root, "servings_estimated"));

            JsonNode serving = root.path("amount_per_serving");
            nr.setServingCalories(getDouble(serving, "calories"));
            nr.setServingTotalFatG(getDouble(serving, "total_fat_g"));
            nr.setServingSaturatedFatG(getDouble(serving, "saturated_fat_g"));
            nr.setServingCholesterolMg(getDouble(serving, "cholesterol_mg"));
            nr.setServingSodiumMg(getDouble(serving, "sodium_mg"));
            nr.setServingCarbohydrateG(getDouble(serving, "total_carbohydrate_g"));
            nr.setServingFiberG(getDouble(serving, "dietary_fiber_g"));
            nr.setServingSugarsG(getDouble(serving, "total_sugars_g"));
            nr.setServingProteinG(getDouble(serving, "protein_g"));
            nr.setServingVitaminDMcg(getDouble(serving, "vitamin_d_mcg"));
            nr.setServingCalciumMg(getDouble(serving, "calcium_mg"));
            nr.setServingIronMg(getDouble(serving, "iron_mg"));
            nr.setServingPotassiumMg(getDouble(serving, "potassium_mg"));

            JsonNode total = root.path("nutrition_total");
            nr.setTotalCalories(getDouble(total, "calories"));
            nr.setTotalFatG(getDouble(total, "total_fat_g"));
            nr.setTotalSaturatedFatG(getDouble(total, "saturated_fat_g"));
            nr.setTotalCholesterolMg(getDouble(total, "cholesterol_mg"));
            nr.setTotalSodiumMg(getDouble(total, "sodium_mg"));
            nr.setTotalCarbohydrateG(getDouble(total, "total_carbohydrate_g"));
            nr.setTotalFiberG(getDouble(total, "dietary_fiber_g"));
            nr.setTotalSugarsG(getDouble(total, "total_sugars_g"));
            nr.setTotalProteinG(getDouble(total, "protein_g"));
            nr.setTotalVitaminDMcg(getDouble(total, "vitamin_d_mcg"));
            nr.setTotalCalciumMg(getDouble(total, "calcium_mg"));
            nr.setTotalIronMg(getDouble(total, "iron_mg"));
            nr.setTotalPotassiumMg(getDouble(total, "potassium_mg"));

            nutritionResultRepository.save(nr);

            List<IngredientResult> existing = ingredientResultRepository.findByNutritionResultResultId(nr.getResultId());
            if (existing.isEmpty()) {
                JsonNode ingredients = root.path("ingredients");
                if (ingredients.isArray()) {
                    List<IngredientResult> ingredientList = new ArrayList<>();
                    for (JsonNode ing : ingredients) {
                        IngredientResult ir = new IngredientResult();
                        ir.setNutritionResult(nr);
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
            }

            return true;
        } catch (Exception e) {
            System.err.println("Repair failed for result_id " + nr.getResultId() + ": " + e.getMessage());
            return false;
        }
    }

    private String extractJsonBlock(String text) {
        String trimmed = text.trim();
        if (trimmed.startsWith("```")) {
            int firstNewline = trimmed.indexOf('\n');
            int lastFence = trimmed.lastIndexOf("```");
            if (firstNewline != -1 && lastFence > firstNewline) {
                return trimmed.substring(firstNewline + 1, lastFence).trim();
            }
        }
        return trimmed;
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
