package edu.utem.ftmk.masakgramprompt.service;

import edu.utem.ftmk.masakgramprompt.model.*;
import edu.utem.ftmk.masakgramprompt.repository.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.*;
import java.util.stream.*;

@Service
public class HallucinationDetectionService {

    @Autowired
    private ExperimentRepository experimentRepository;

    @Autowired
    private IngredientResultRepository ingredientResultRepository;

    @Autowired
    private GroundTruthReelRepository groundTruthReelRepository;

    @Autowired
    private GroundTruthIngredientRepository groundTruthIngredientRepository;

    @Transactional
    public DetectionResult detectAll() {
        List<Experiment> completed = experimentRepository.findByStatus("completed");
        int processed = 0, hallucinated = 0, correct = 0;

        for (Experiment exp : completed) {
            if (exp.getNutritionResults() == null) continue;

            Optional<GroundTruthReel> gtReel = groundTruthReelRepository
                    .findByTranscriptTranscriptId(exp.getTranscript().getTranscriptId());
            if (gtReel.isEmpty()) continue;

            List<GroundTruthIngredient> gtIngredients = groundTruthIngredientRepository
                    .findByGroundTruthReelGtReelId(gtReel.get().getGtReelId());

            Set<String> gtNormalized = gtIngredients.stream()
                    .map(gti -> normalize(gti.getNameEn()))
                    .filter(n -> !n.isEmpty())
                    .collect(Collectors.toSet());

            gtIngredients.stream()
                    .map(gti -> normalize(gti.getNameOriginal()))
                    .filter(n -> !n.isEmpty())
                    .forEach(gtNormalized::add);

            for (NutritionResult nr : exp.getNutritionResults()) {
                if (nr.getIngredientResults() == null) continue;
                for (IngredientResult ir : nr.getIngredientResults()) {
                    if (ir.getHallucinationFlag() != null) continue;
                    boolean isHall = !matchAgainstGroundTruth(ir, gtNormalized);
                    ir.setHallucinationFlag(isHall);
                    ingredientResultRepository.save(ir);
                    processed++;
                    if (isHall) hallucinated++;
                    else correct++;
                }
            }
        }

        return new DetectionResult(processed, hallucinated, correct);
    }

    private boolean matchAgainstGroundTruth(IngredientResult ir, Set<String> gtNormalized) {
        String nameEn = normalize(ir.getNameEn());
        String nameOrig = normalize(ir.getNameOriginal());

        if (!nameEn.isEmpty() && gtNormalized.contains(nameEn)) return true;
        if (!nameOrig.isEmpty() && gtNormalized.contains(nameOrig)) return true;

        for (String gt : gtNormalized) {
            if (nameEn.contains(gt) || gt.contains(nameEn)) return true;
            if (nameOrig.contains(gt) || gt.contains(nameOrig)) return true;
        }

        return false;
    }

    private String normalize(String s) {
        if (s == null) return "";
        return s.toLowerCase().trim().replaceAll("[^a-z0-9\\s]", "").replaceAll("\\s+", " ").trim();
    }

    public static class DetectionResult {
        private final int processed;
        private final int hallucinated;
        private final int correct;
        public DetectionResult(int processed, int hallucinated, int correct) {
            this.processed = processed; this.hallucinated = hallucinated; this.correct = correct;
        }
        public int getProcessed() { return processed; }
        public int getHallucinated() { return hallucinated; }
        public int getCorrect() { return correct; }
    }
}
