package edu.utem.ftmk.masakgramprompt.service;

import edu.utem.ftmk.masakgramprompt.dto.*;
import edu.utem.ftmk.masakgramprompt.model.*;
import edu.utem.ftmk.masakgramprompt.repository.ExperimentRepository;
import edu.utem.ftmk.masakgramprompt.repository.GroundTruthIngredientRepository;
import edu.utem.ftmk.masakgramprompt.repository.GroundTruthReelRepository;
import edu.utem.ftmk.masakgramprompt.repository.IngredientResultRepository;
import edu.utem.ftmk.masakgramprompt.repository.LlmModelRepository;
import edu.utem.ftmk.masakgramprompt.repository.NutritionResultRepository;
import edu.utem.ftmk.masakgramprompt.repository.PromptTechniqueRepository;
import edu.utem.ftmk.masakgramprompt.repository.ReelRepository;
import edu.utem.ftmk.masakgramprompt.repository.TranscriptRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import java.util.*;

@Service
@Transactional(readOnly = true)
public class DashboardService {

    @Autowired
    private ExperimentRepository experimentRepository;

    @Autowired
    private NutritionResultRepository nutritionResultRepository;

    @Autowired
    private IngredientResultRepository ingredientResultRepository;

    @Autowired
    private GroundTruthReelRepository groundTruthReelRepository;

    @Autowired
    private GroundTruthIngredientRepository groundTruthIngredientRepository;

    @Autowired
    private ReelRepository reelRepository;

    @Autowired
    private TranscriptRepository transcriptRepository;

    @Autowired
    private LlmModelRepository llmModelRepository;

    @Autowired
    private PromptTechniqueRepository promptTechniqueRepository;

    public DashboardSummary getSummary() {
        DashboardSummary s = new DashboardSummary();
        List<Object[]> statusCounts = experimentRepository.countByStatus();
        long total = 0, completed = 0, failed = 0, running = 0;
        for (Object[] row : statusCounts) {
            String st = (String) row[0];
            long cnt = (Long) row[1];
            total += cnt;
            switch (st) {
                case "completed": completed = cnt; break;
                case "failed": failed = cnt; break;
                case "running": running = cnt; break;
            }
        }
        s.setTotalExperiments(total);
        s.setCompleted(completed);
        s.setFailed(failed);
        s.setRunning(running);
        s.setCompletionRate(total > 0 ? Math.round((double) completed / total * 10000.0) / 100.0 : 0);

        s.setTotalReels(reelRepository.count());
        s.setTranscriptsTotal(transcriptRepository.count());
        s.setTranscriptsProcessed(experimentRepository.countTranscriptsWithExperiments());
        s.setTotalGroundTruthIngredients(groundTruthIngredientRepository.count());
        s.setTotalModelIngredients(ingredientResultRepository.count());

        long jsonValid = nutritionResultRepository.countJsonValidCompleted();
        long jsonInvalid = nutritionResultRepository.countJsonInvalidCompleted();
        s.setJsonValidCount(jsonValid);
        s.setJsonInvalidCount(jsonInvalid);
        s.setJsonValidRate(jsonValid + jsonInvalid > 0
                ? Math.round((double) jsonValid / (jsonValid + jsonInvalid) * 10000.0) / 100.0 : 0);

        s.setHallucinatedCount(ingredientResultRepository.countHallucinated());
        s.setCorrectCount(ingredientResultRepository.countCorrect());
        s.setUncheckedCount(ingredientResultRepository.countUnchecked());

        return s;
    }

    public List<PerformanceMatrixRow> getPerformanceMatrix() {
        List<Experiment> experiments = experimentRepository.findAllWithDetails();
        Map<String, PerformanceMatrixRow> matrix = new LinkedHashMap<>();

        for (Experiment e : experiments) {
            String key = e.getLlmModel().getModelName() + "|" + e.getPromptTechnique().getTechniqueName();
            PerformanceMatrixRow row = matrix.computeIfAbsent(key, k -> {
                PerformanceMatrixRow r = new PerformanceMatrixRow();
                r.setModelName(e.getLlmModel().getModelName());
                r.setTechniqueName(e.getPromptTechnique().getTechniqueName());
                return r;
            });
            row.setExperimentCount(row.getExperimentCount() + 1);
            if ("completed".equals(e.getStatus())) {
                row.setCompletedCount(row.getCompletedCount() + 1);
            } else if ("failed".equals(e.getStatus())) {
                row.setFailedCount(row.getFailedCount() + 1);
            }
        }

        // Add json valid counts
        for (Map.Entry<String, PerformanceMatrixRow> entry : matrix.entrySet()) {
            PerformanceMatrixRow row = entry.getValue();
            String[] parts = entry.getKey().split("\\|");
            long validCount = countJsonValidForModelTechnique(parts[0], parts[1]);
            row.setJsonValidCount(validCount);
            row.setJsonValidRate(row.getCompletedCount() > 0
                    ? Math.round((double) validCount / row.getCompletedCount() * 10000.0) / 100.0 : 0);
            row.setHallucinatedCount(countHallucinatedForModelTechnique(parts[0], parts[1]));
        }

        return new ArrayList<>(matrix.values());
    }

    private long countJsonValidForModelTechnique(String modelName, String techniqueName) {
        List<Experiment> exps = experimentRepository.findAllWithDetails();
        return exps.stream()
                .filter(e -> e.getLlmModel().getModelName().equals(modelName)
                        && e.getPromptTechnique().getTechniqueName().equals(techniqueName)
                        && "completed".equals(e.getStatus())
                        && e.getNutritionResults() != null)
                .flatMap(e -> e.getNutritionResults().stream())
                .filter(nr -> Boolean.TRUE.equals(nr.getJsonValid()))
                .count();
    }

    private long countHallucinatedForModelTechnique(String modelName, String techniqueName) {
        List<Experiment> exps = experimentRepository.findAllWithDetails();
        return exps.stream()
                .filter(e -> e.getLlmModel().getModelName().equals(modelName)
                        && e.getPromptTechnique().getTechniqueName().equals(techniqueName))
                .flatMap(e -> {
                    if (e.getNutritionResults() == null) return java.util.stream.Stream.empty();
                    return e.getNutritionResults().stream();
                })
                .flatMap(nr -> nr.getIngredientResults().stream())
                .filter(ir -> Boolean.TRUE.equals(ir.getHallucinationFlag()))
                .count();
    }

    public List<ExperimentListItem> getExperimentList() {
        return getExperimentListPaged(0, Integer.MAX_VALUE).getContent();
    }

    public PaginatedResponse<ExperimentListItem> getExperimentListPaged(int page, int size) {
        Page<Experiment> pageResult = experimentRepository.findAllWithDetailsPaged(PageRequest.of(page, size));
        List<ExperimentListItem> items = new ArrayList<>();
        for (Experiment e : pageResult.getContent()) {
            ExperimentListItem item = mapToListItem(e);
            items.add(item);
        }
        return new PaginatedResponse<>(items, page, size, pageResult.getTotalElements());
    }

    private ExperimentListItem mapToListItem(Experiment e) {
        ExperimentListItem item = new ExperimentListItem();
        item.setExperimentId(e.getExperimentId());
        item.setModelName(e.getLlmModel().getModelName());
        item.setTechniqueName(e.getPromptTechnique().getTechniqueName());
        item.setTranscriptId(e.getTranscript().getTranscriptId());
        item.setReelNo(Integer.parseInt(e.getTranscript().getReel().getReelIdInstagram()));
        item.setReelDescription(e.getTranscript().getReel().getDescription());
        item.setRagEnabled(e.isRagEnabled());
        item.setStatus(e.getStatus());
        item.setStartedAt(e.getStartedAt());
        item.setCompletedAt(e.getCompletedAt());

        if (e.getNutritionResults() != null && !e.getNutritionResults().isEmpty()) {
            NutritionResult nr = e.getNutritionResults().iterator().next();
            item.setJsonValid(nr.getJsonValid());
            item.setHallucinatedCount(nr.getIngredientResults().stream()
                    .filter(ir -> Boolean.TRUE.equals(ir.getHallucinationFlag()))
                    .count());
        }
        return item;
    }

    public Optional<ExperimentDetail> getExperimentDetail(int id) {
        return experimentRepository.findByIdWithDetails(id).map(e -> {
            ExperimentDetail d = new ExperimentDetail();
            d.setExperiment(e);
            if (e.getNutritionResults() != null && !e.getNutritionResults().isEmpty()) {
                NutritionResult nr = e.getNutritionResults().iterator().next();
                d.setNutritionResult(nr);
                d.setIngredients(nr.getIngredientResults());
            }
            groundTruthReelRepository.findByTranscriptTranscriptId(e.getTranscript().getTranscriptId())
                .ifPresent(gtReel -> {
                    d.setGroundTruthReel(gtReel);
                    d.setGroundTruthIngredients(
                        groundTruthIngredientRepository.findByGroundTruthReelGtReelId(gtReel.getGtReelId())
                    );
                });
            return d;
        });
    }

    public HallucinationReport getHallucinationReport() {
        HallucinationReport report = new HallucinationReport();
        long total = ingredientResultRepository.count();
        long hall = ingredientResultRepository.countHallucinated();
        long corr = ingredientResultRepository.countCorrect();
        long unchecked = ingredientResultRepository.countUnchecked();
        report.setTotalModelIngredients(total);
        report.setHallucinated(hall);
        report.setCorrect(corr);
        report.setUnchecked(unchecked);
        report.setHallucinationRate(hall + corr > 0
                ? Math.round((double) hall / (hall + corr) * 10000.0) / 100.0 : 0);

        List<Experiment> allExps = experimentRepository.findAllWithDetails();

        // By model
        List<HallucinationByModel> byModel = new ArrayList<>();
        List<LlmModel> models = llmModelRepository.findAll();
        for (LlmModel m : models) {
            HallucinationByModel hbm = new HallucinationByModel();
            hbm.setModelName(m.getModelName());
            long mTotal = 0, mHall = 0, mCorr = 0, mUnchecked = 0;
            for (Experiment e : allExps) {
                if (!e.getLlmModel().getModelName().equals(m.getModelName())) continue;
                if (e.getNutritionResults() == null) continue;
                for (NutritionResult nr : e.getNutritionResults()) {
                    for (IngredientResult ir : nr.getIngredientResults()) {
                        mTotal++;
                        if (Boolean.TRUE.equals(ir.getHallucinationFlag())) mHall++;
                        else if (Boolean.FALSE.equals(ir.getHallucinationFlag())) mCorr++;
                        else mUnchecked++;
                    }
                }
            }
            hbm.setTotalIngredients(mTotal);
            hbm.setHallucinated(mHall);
            hbm.setCorrect(mCorr);
            hbm.setUnchecked(mUnchecked);
            hbm.setHallucinationRate(mHall + mCorr > 0
                    ? Math.round((double) mHall / (mHall + mCorr) * 10000.0) / 100.0 : 0);
            byModel.add(hbm);
        }
        report.setByModel(byModel);

        // By reel
        List<HallucinationByReel> byReel = new ArrayList<>();
        List<Reel> reels = reelRepository.findAll();
        for (Reel r : reels) {
            HallucinationByReel hbr = new HallucinationByReel();
            hbr.setReelNo(Integer.parseInt(r.getReelIdInstagram()));
            hbr.setReelDescription(r.getDescription());

            long rTotal = 0, rHall = 0, rCorr = 0, rUnchecked = 0;
            for (Experiment e : allExps) {
                if (e.getTranscript().getReel().getReelId() != r.getReelId()) continue;
                if (e.getNutritionResults() == null) continue;
                for (NutritionResult nr : e.getNutritionResults()) {
                    for (IngredientResult ir : nr.getIngredientResults()) {
                        rTotal++;
                        if (Boolean.TRUE.equals(ir.getHallucinationFlag())) rHall++;
                        else if (Boolean.FALSE.equals(ir.getHallucinationFlag())) rCorr++;
                        else rUnchecked++;
                    }
                }
            }
            hbr.setTotalIngredients(rTotal);
            hbr.setHallucinated(rHall);
            hbr.setCorrect(rCorr);
            hbr.setUnchecked(rUnchecked);
            hbr.setHallucinationRate(rHall + rCorr > 0
                    ? Math.round((double) rHall / (rHall + rCorr) * 10000.0) / 100.0 : 0);
            byReel.add(hbr);
        }
        report.setByReel(byReel);

        // By combination (model + technique)
        List<HallucinationByCombination> byCombination = new ArrayList<>();
        List<LlmModel> allModels = llmModelRepository.findAll();
        List<PromptTechnique> allTechniques = promptTechniqueRepository.findAll();
        for (LlmModel m : allModels) {
            for (PromptTechnique t : allTechniques) {
                HallucinationByCombination hbc = new HallucinationByCombination();
                hbc.setModelName(m.getModelName());
                hbc.setTechniqueName(t.getTechniqueName());
                long cTotalRuns = 0, cSuccessful = 0, cFailed = 0;
                long cTotal = 0, cHall = 0, cCorr = 0;
                for (Experiment e : allExps) {
                    if (!e.getLlmModel().getModelName().equals(m.getModelName())) continue;
                    if (!e.getPromptTechnique().getTechniqueName().equals(t.getTechniqueName())) continue;
                    cTotalRuns++;
                    if ("completed".equals(e.getStatus())) cSuccessful++;
                    else if ("failed".equals(e.getStatus())) cFailed++;
                    if (e.getNutritionResults() == null) continue;
                    for (NutritionResult nr : e.getNutritionResults()) {
                        for (IngredientResult ir : nr.getIngredientResults()) {
                            cTotal++;
                            if (Boolean.TRUE.equals(ir.getHallucinationFlag())) cHall++;
                            else if (Boolean.FALSE.equals(ir.getHallucinationFlag())) cCorr++;
                        }
                    }
                }
                if (cTotalRuns == 0) continue;
                hbc.setTotalRuns(cTotalRuns);
                hbc.setSuccessful(cSuccessful);
                hbc.setFailed(cFailed);
                hbc.setTotalIngredients(cTotal);
                hbc.setHallucinated(cHall);
                hbc.setCorrect(cCorr);
                hbc.setHallucinationRate(cHall + cCorr > 0
                        ? Math.round((double) cHall / (cHall + cCorr) * 10000.0) / 100.0 : 0);
                byCombination.add(hbc);
            }
        }
        report.setByCombination(byCombination);

        return report;
    }
}
