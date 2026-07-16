package edu.utem.ftmk.masakgramprompt.controller;

import edu.utem.ftmk.masakgramprompt.model.*;
import edu.utem.ftmk.masakgramprompt.repository.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.io.ByteArrayOutputStream;
import java.io.OutputStreamWriter;
import java.nio.charset.StandardCharsets;
import java.util.List;

@RestController
@RequestMapping("/api/export")
public class ExportController {

    @Autowired private ExperimentRepository experimentRepository;
    @Autowired private NutritionResultRepository nutritionResultRepository;
    @Autowired private IngredientResultRepository ingredientResultRepository;
    @Autowired private GroundTruthReelRepository groundTruthReelRepository;
    @Autowired private GroundTruthIngredientRepository groundTruthIngredientRepository;
    @Autowired private LlmModelRepository llmModelRepository;
    @Autowired private PromptTechniqueRepository promptTechniqueRepository;

    @GetMapping("/layer1a_exact_match")
    public ResponseEntity<byte[]> layer1aExactMatch() {
        List<Experiment> exps = experimentRepository.findAllWithDetails();
        String header = "Experiment ID,Model,Technique,Ingredient Name,Predicted Name,Ground Truth Name,Exact Match\n";
        List<String[]> rows = new java.util.ArrayList<>();
        for (Experiment e : exps) {
            if (e.getNutritionResults() == null) continue;
            for (NutritionResult nr : e.getNutritionResults()) {
                List<GroundTruthIngredient> gtList = groundTruthIngredientRepository
                    .findByGroundTruthReelGtReelId(
                        groundTruthReelRepository.findByTranscriptTranscriptId(e.getTranscript().getTranscriptId())
                            .map(GroundTruthReel::getGtReelId).orElse(-1));
                for (IngredientResult ir : nr.getIngredientResults()) {
                    boolean match = false;
                    for (GroundTruthIngredient gt : gtList) {
                        if (ir.getNameEn() != null && gt.getNameEn() != null
                            && ir.getNameEn().equalsIgnoreCase(gt.getNameEn())) {
                            match = true; break;
                        }
                    }
                    rows.add(new String[]{
                        String.valueOf(e.getExperimentId()),
                        e.getLlmModel().getModelName(),
                        e.getPromptTechnique().getTechniqueName(),
                        ir.getNameEn() != null ? ir.getNameEn() : ir.getNameOriginal(),
                        ir.getNameEn() != null ? ir.getNameEn() : "",
                        gtList.isEmpty() ? "" : gtList.get(0).getNameEn(),
                        match ? "1" : "0"
                    });
                }
            }
        }
        return ResponseEntity.ok().headers(makeHeaders("layer1a_exact_match.csv"))
            .body(toCsvBytes("Experiment ID,Model,Technique,Ingredient Name,Predicted Name,Ground Truth Name,Exact Match\n", rows));
    }

    @GetMapping("/layer1b_text_similarity")
    public ResponseEntity<byte[]> layer1bTextSimilarity() {
        List<String[]> rows = new java.util.ArrayList<>();
        String header = "Experiment ID,Model,Technique,Ingredient,Predicted Name,GT Name,Similarity Score\n";
        for (Experiment e : experimentRepository.findAllWithDetails()) {
            if (e.getNutritionResults() == null) continue;
            for (NutritionResult nr : e.getNutritionResults()) {
                int gtReelId = groundTruthReelRepository.findByTranscriptTranscriptId(e.getTranscript().getTranscriptId())
                    .map(GroundTruthReel::getGtReelId).orElse(-1);
                List<GroundTruthIngredient> gtList = gtReelId > 0
                    ? groundTruthIngredientRepository.findByGroundTruthReelGtReelId(gtReelId) : List.of();
                for (IngredientResult ir : nr.getIngredientResults()) {
                    double bestSim = 0;
                    for (GroundTruthIngredient gt : gtList) {
                        if (ir.getNameEn() != null && gt.getNameEn() != null) {
                            double sim = jaccardSimilarity(ir.getNameEn().toLowerCase(), gt.getNameEn().toLowerCase());
                            if (sim > bestSim) bestSim = sim;
                        }
                    }
                    rows.add(new String[]{
                        String.valueOf(e.getExperimentId()),
                        e.getLlmModel().getModelName(),
                        e.getPromptTechnique().getTechniqueName(),
                        ir.getNameEn() != null ? ir.getNameEn() : ir.getNameOriginal(),
                        ir.getNameEn() != null ? ir.getNameEn() : "",
                        gtList.isEmpty() ? "" : gtList.get(0).getNameEn(),
                        String.format("%.4f", bestSim)
                    });
                }
            }
        }
        return ResponseEntity.ok().headers(makeHeaders("layer1b_text_similarity.csv"))
            .body(toCsvBytes(header, rows));
    }

    @GetMapping("/layer2a_numeric_quantity")
    public ResponseEntity<byte[]> layer2aNumericQuantity() {
        String header = "Experiment ID,Model,Technique,Ingredient,Predicted Qty,GT Qty,Error\n";
        List<String[]> rows = new java.util.ArrayList<>();
        for (Experiment e : experimentRepository.findAllWithDetails()) {
            if (e.getNutritionResults() == null) continue;
            for (NutritionResult nr : e.getNutritionResults()) {
                int gtReelId = groundTruthReelRepository.findByTranscriptTranscriptId(e.getTranscript().getTranscriptId())
                    .map(GroundTruthReel::getGtReelId).orElse(-1);
                List<GroundTruthIngredient> gtList = gtReelId > 0
                    ? groundTruthIngredientRepository.findByGroundTruthReelGtReelId(gtReelId) : List.of();
                for (IngredientResult ir : nr.getIngredientResults()) {
                    double error = -1;
                    String gtVal = "";
                    for (GroundTruthIngredient gt : gtList) {
                        if (ir.getNameEn() != null && gt.getNameEn() != null
                            && ir.getNameEn().equalsIgnoreCase(gt.getNameEn())) {
                            if (ir.getQuantityValue() != null && gt.getQuantityValueCulinary() != null) {
                                error = Math.abs(ir.getQuantityValue() - gt.getQuantityValueCulinary());
                                gtVal = String.valueOf(gt.getQuantityValueCulinary());
                            }
                            break;
                        }
                    }
                    rows.add(new String[]{
                        String.valueOf(e.getExperimentId()),
                        e.getLlmModel().getModelName(),
                        e.getPromptTechnique().getTechniqueName(),
                        ir.getNameEn() != null ? ir.getNameEn() : ir.getNameOriginal(),
                        ir.getQuantityValue() != null ? String.valueOf(ir.getQuantityValue()) : "",
                        gtVal,
                        error >= 0 ? String.format("%.2f", error) : ""
                    });
                }
            }
        }
        return ResponseEntity.ok().headers(makeHeaders("layer2a_numeric_quantity.csv"))
            .body(toCsvBytes(header, rows));
    }

    @GetMapping("/layer2b_numeric_nutrition")
    public ResponseEntity<byte[]> layer2bNumericNutrition() {
        String header = "Experiment ID,Model,Technique,Ingredient,Nutrient,Predicted Value,GT Value,Error\n";
        List<String[]> rows = new java.util.ArrayList<>();
        String[] nutrients = {"calories", "protein_g", "total_fat_g", "sodium_mg"};
        for (Experiment e : experimentRepository.findAllWithDetails()) {
            if (e.getNutritionResults() == null) continue;
            for (NutritionResult nr : e.getNutritionResults()) {
                int gtReelId = groundTruthReelRepository.findByTranscriptTranscriptId(e.getTranscript().getTranscriptId())
                    .map(GroundTruthReel::getGtReelId).orElse(-1);
                List<GroundTruthIngredient> gtList = gtReelId > 0
                    ? groundTruthIngredientRepository.findByGroundTruthReelGtReelId(gtReelId) : List.of();
                for (IngredientResult ir : nr.getIngredientResults()) {
                    for (String nut : nutrients) {
                        double predVal = getIngredientNutrient(ir, nut);
                        double gtVal = 0;
                        for (GroundTruthIngredient gt : gtList) {
                            if (ir.getNameEn() != null && gt.getNameEn() != null
                                && ir.getNameEn().equalsIgnoreCase(gt.getNameEn())) {
                                gtVal = getGroundTruthNutrient(gt, nut);
                                break;
                            }
                        }
                        rows.add(new String[]{
                            String.valueOf(e.getExperimentId()), e.getLlmModel().getModelName(),
                            e.getPromptTechnique().getTechniqueName(),
                            ir.getNameEn() != null ? ir.getNameEn() : ir.getNameOriginal(),
                            nut, String.format("%.2f", predVal), String.format("%.2f", gtVal),
                            String.format("%.2f", Math.abs(predVal - gtVal))
                        });
                    }
                }
            }
        }
        return ResponseEntity.ok().headers(makeHeaders("layer2b_numeric_nutrition.csv"))
            .body(toCsvBytes(header, rows));
    }

    @GetMapping("/layer2c_nutrition_totals")
    public ResponseEntity<byte[]> layer2cNutritionTotals() {
        String header = "Experiment ID,Model,Technique,Calories,Protein(g),Fat(g),Sodium(mg),Carbs(g),Fiber(g),Sugars(g)\n";
        List<String[]> rows = new java.util.ArrayList<>();
        for (Experiment e : experimentRepository.findAllWithDetails()) {
            if (e.getNutritionResults() == null) continue;
            for (NutritionResult nr : e.getNutritionResults()) {
                rows.add(new String[]{
                    String.valueOf(e.getExperimentId()), e.getLlmModel().getModelName(),
                    e.getPromptTechnique().getTechniqueName(),
                    nr.getTotalCalories() != null ? String.valueOf(nr.getTotalCalories()) : "",
                    nr.getTotalProteinG() != null ? String.valueOf(nr.getTotalProteinG()) : "",
                    nr.getTotalFatG() != null ? String.valueOf(nr.getTotalFatG()) : "",
                    nr.getTotalSodiumMg() != null ? String.valueOf(nr.getTotalSodiumMg()) : "",
                    nr.getTotalCarbohydrateG() != null ? String.valueOf(nr.getTotalCarbohydrateG()) : "",
                    nr.getTotalFiberG() != null ? String.valueOf(nr.getTotalFiberG()) : "",
                    nr.getTotalSugarsG() != null ? String.valueOf(nr.getTotalSugarsG()) : ""
                });
            }
        }
        return ResponseEntity.ok().headers(makeHeaders("layer2c_nutrition_totals.csv"))
            .body(toCsvBytes(header, rows));
    }

    @GetMapping("/layer3a_json_validity")
    public ResponseEntity<byte[]> layer3aJsonValidity() {
        String header = "Experiment ID,Model,Technique,Status,JSON Valid,Raw JSON\n";
        List<String[]> rows = new java.util.ArrayList<>();
        for (Experiment e : experimentRepository.findAllWithDetails()) {
            String jsonValid = "";
            String rawJson = "";
            if (e.getNutritionResults() != null && !e.getNutritionResults().isEmpty()) {
                NutritionResult nr = e.getNutritionResults().iterator().next();
                jsonValid = nr.getJsonValid() != null ? (nr.getJsonValid() ? "1" : "0") : "";
                rawJson = nr.getRawJsonOutput() != null ? nr.getRawJsonOutput() : "";
            }
            rows.add(new String[]{
                String.valueOf(e.getExperimentId()), e.getLlmModel().getModelName(),
                e.getPromptTechnique().getTechniqueName(), e.getStatus(), jsonValid, rawJson
            });
        }
        return ResponseEntity.ok().headers(makeHeaders("layer3a_json_validity.csv"))
            .body(toCsvBytes(header, rows));
    }

    @GetMapping("/layer3b_hallucination")
    public ResponseEntity<byte[]> layer3bHallucination() {
        String header = "Experiment ID,Model,Technique,Ingredient Name,Hallucination Flag\n";
        List<String[]> rows = new java.util.ArrayList<>();
        for (Experiment e : experimentRepository.findAllWithDetails()) {
            if (e.getNutritionResults() == null) continue;
            for (NutritionResult nr : e.getNutritionResults()) {
                for (IngredientResult ir : nr.getIngredientResults()) {
                    String hall = ir.getHallucinationFlag() != null ? (ir.getHallucinationFlag() ? "1" : "0") : "";
                    rows.add(new String[]{
                        String.valueOf(e.getExperimentId()), e.getLlmModel().getModelName(),
                        e.getPromptTechnique().getTechniqueName(),
                        ir.getNameEn() != null ? ir.getNameEn() : ir.getNameOriginal(), hall
                    });
                }
            }
        }
        return ResponseEntity.ok().headers(makeHeaders("layer3b_hallucination.csv"))
            .body(toCsvBytes(header, rows));
    }

    @GetMapping("/layer3c_ingredient_detection")
    public ResponseEntity<byte[]> layer3cIngredientDetection() {
        String header = "Experiment ID,Model,Technique,GT Ingredient,Detected,Detection Status\n";
        List<String[]> rows = new java.util.ArrayList<>();
        for (Experiment e : experimentRepository.findAllWithDetails()) {
            int gtReelId = groundTruthReelRepository.findByTranscriptTranscriptId(e.getTranscript().getTranscriptId())
                .map(GroundTruthReel::getGtReelId).orElse(-1);
            if (gtReelId < 0) continue;
            List<GroundTruthIngredient> gtList = groundTruthIngredientRepository.findByGroundTruthReelGtReelId(gtReelId);
            for (GroundTruthIngredient gt : gtList) {
                boolean detected = false;
                if (e.getNutritionResults() != null) {
                    for (NutritionResult nr : e.getNutritionResults()) {
                        for (IngredientResult ir : nr.getIngredientResults()) {
                            if (ir.getNameEn() != null && gt.getNameEn() != null
                                && ir.getNameEn().equalsIgnoreCase(gt.getNameEn())) {
                                detected = true; break;
                            }
                        }
                        if (detected) break;
                    }
                }
                rows.add(new String[]{
                    String.valueOf(e.getExperimentId()), e.getLlmModel().getModelName(),
                    e.getPromptTechnique().getTechniqueName(),
                    gt.getNameEn() != null ? gt.getNameEn() : gt.getNameOriginal(),
                    detected ? gt.getNameEn() : "",
                    detected ? "DETECTED" : "MISSED"
                });
            }
        }
        return ResponseEntity.ok().headers(makeHeaders("layer3c_ingredient_detection.csv"))
            .body(toCsvBytes(header, rows));
    }

    private double getIngredientNutrient(IngredientResult ir, String nutrient) {
        switch (nutrient) {
            case "calories": return ir.getCalories() != null ? ir.getCalories() : 0;
            case "protein_g": return ir.getProteinG() != null ? ir.getProteinG() : 0;
            case "total_fat_g": return ir.getTotalFatG() != null ? ir.getTotalFatG() : 0;
            case "sodium_mg": return ir.getSodiumMg() != null ? ir.getSodiumMg() : 0;
            default: return 0;
        }
    }

    private double getGroundTruthNutrient(GroundTruthIngredient gt, String nutrient) {
        switch (nutrient) {
            case "calories": return gt.getCalories() != null ? gt.getCalories() : 0;
            case "protein_g": return gt.getProteinG() != null ? gt.getProteinG() : 0;
            case "total_fat_g": return gt.getTotalFatG() != null ? gt.getTotalFatG() : 0;
            case "sodium_mg": return gt.getSodiumMg() != null ? gt.getSodiumMg() : 0;
            default: return 0;
        }
    }

    private double jaccardSimilarity(String a, String b) {
        if (a == null || b == null) return 0;
        java.util.Set<String> setA = new java.util.HashSet<>();
        java.util.Set<String> setB = new java.util.HashSet<>();
        for (int i = 0; i < a.length() - 1; i++) setA.add(a.substring(i, i + 2));
        for (int i = 0; i < b.length() - 1; i++) setB.add(b.substring(i, i + 2));
        if (setA.isEmpty() && setB.isEmpty()) return a.equals(b) ? 1 : 0;
        java.util.Set<String> intersection = new java.util.HashSet<>(setA);
        intersection.retainAll(setB);
        java.util.Set<String> union = new java.util.HashSet<>(setA);
        union.addAll(setB);
        return (double) intersection.size() / union.size();
    }

    private HttpHeaders makeHeaders(String filename) {
        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.parseMediaType("text/csv"));
        headers.setContentDispositionFormData("attachment", filename);
        return headers;
    }

    private byte[] toCsvBytes(String header, List<String[]> rows) {
        try (ByteArrayOutputStream baos = new ByteArrayOutputStream();
             OutputStreamWriter w = new OutputStreamWriter(baos, StandardCharsets.UTF_8)) {
            w.write('\ufeff');
            w.write(header);
            for (String[] row : rows) {
                StringBuilder sb = new StringBuilder();
                for (int i = 0; i < row.length; i++) {
                    if (i > 0) sb.append(',');
                    String val = row[i] != null ? row[i] : "";
                    if (val.contains(",") || val.contains("\"") || val.contains("\n")) {
                        sb.append('"').append(val.replace("\"", "\"\"")).append('"');
                    } else {
                        sb.append(val);
                    }
                }
                sb.append('\n');
                w.write(sb.toString());
            }
            w.flush();
            return baos.toByteArray();
        } catch (Exception e) {
            return new byte[0];
        }
    }
}