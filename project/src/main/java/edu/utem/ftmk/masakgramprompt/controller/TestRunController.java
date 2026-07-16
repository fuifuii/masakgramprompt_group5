package edu.utem.ftmk.masakgramprompt.controller;

import edu.utem.ftmk.masakgramprompt.dto.RunSelectedRequest;
import edu.utem.ftmk.masakgramprompt.dto.TestRunRequest;
import edu.utem.ftmk.masakgramprompt.dto.TestRunResponse;
import edu.utem.ftmk.masakgramprompt.model.Experiment;
import edu.utem.ftmk.masakgramprompt.model.LlmModel;
import edu.utem.ftmk.masakgramprompt.model.PromptTechnique;
import edu.utem.ftmk.masakgramprompt.model.Transcript;
import edu.utem.ftmk.masakgramprompt.repository.ExperimentRepository;
import edu.utem.ftmk.masakgramprompt.repository.LlmModelRepository;
import edu.utem.ftmk.masakgramprompt.repository.PromptTechniqueRepository;
import edu.utem.ftmk.masakgramprompt.repository.TranscriptRepository;
import edu.utem.ftmk.masakgramprompt.service.BatchControlService;
import edu.utem.ftmk.masakgramprompt.service.PipelineService;
import edu.utem.ftmk.masakgramprompt.service.PromptService;
import edu.utem.ftmk.masakgramprompt.service.ResultParserService;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.util.*;

@RestController
@RequestMapping("/api")
public class TestRunController {

    private final PipelineService pipelineService;
    private final ExperimentRepository experimentRepository;
    private final LlmModelRepository llmModelRepository;
    private final PromptTechniqueRepository promptTechniqueRepository;
    private final TranscriptRepository transcriptRepository;
    private final ResultParserService resultParserService;
    private final BatchControlService batchControlService;

    public TestRunController(PipelineService pipelineService,
                             ExperimentRepository experimentRepository,
                             LlmModelRepository llmModelRepository,
                             PromptTechniqueRepository promptTechniqueRepository,
                             TranscriptRepository transcriptRepository,
                             ResultParserService resultParserService,
                             BatchControlService batchControlService) {
        this.pipelineService = pipelineService;
        this.experimentRepository = experimentRepository;
        this.llmModelRepository = llmModelRepository;
        this.promptTechniqueRepository = promptTechniqueRepository;
        this.transcriptRepository = transcriptRepository;
        this.resultParserService = resultParserService;
        this.batchControlService = batchControlService;
    }
    // Original single test-run endpoint — unchanged
    @PostMapping("/test-run")
    public TestRunResponse testRun(@RequestBody TestRunRequest request) {
        String modelName = request.getModelName();
        PromptService.Technique technique = PromptService.Technique.valueOf(
                request.getTechnique().trim().toUpperCase());
        return pipelineService.runSingleTranscriptTest(modelName, technique);
    }

    @PostMapping("/experiments/batch-control")
    public ResponseEntity<Map<String, String>> batchControl(@RequestBody Map<String, String> body) {
        String action = body.get("action");
        switch (action) {
            case "pause"  -> batchControlService.pause();
            case "stop"   -> batchControlService.stop();
            case "continue" -> batchControlService.resumeBatch();
            default -> {
                return ResponseEntity.badRequest().body(Map.of("error", "Invalid action"));
            }
        }
        return ResponseEntity.ok(Map.of("state", batchControlService.getState().name()));
    }

    @GetMapping("/experiments/batch-state")
    public ResponseEntity<Map<String, String>> batchState() {
        return ResponseEntity.ok(Map.of("state", batchControlService.getState().name()));
    }

    @PostMapping("/experiments/reset-stale")
    public ResponseEntity<Map<String, Object>> resetStale() {
        List<Experiment> stale = experimentRepository.findByStatus("running");
        for (Experiment exp : stale) {
            exp.setStatus("failed");
            exp.setCompletedAt(LocalDateTime.now());
            experimentRepository.save(exp);
        }
        return ResponseEntity.ok(Map.of("reset", stale.size()));
    }

    @PostMapping("/experiments/run-selected")
    public ResponseEntity<Map<String, Object>> runSelected(@RequestBody RunSelectedRequest request) {
        int modelId = request.getModelId();
        List<Integer> techniqueIds = request.getTechniqueIds();

        LlmModel llmModel = llmModelRepository.findById(modelId).orElse(null);
        if (llmModel == null) {
            return ResponseEntity.badRequest().body(Map.of("error", "Invalid model ID"));
        }
        if (techniqueIds == null || techniqueIds.isEmpty()) {
            return ResponseEntity.badRequest().body(Map.of("error", "Select at least one technique"));
        }

        String modelTag = llmModel.getModelTag();

        List<Experiment> stale = experimentRepository.findByStatus("running");
        for (Experiment exp : stale) {
            exp.setStatus("failed");
            exp.setCompletedAt(LocalDateTime.now());
            experimentRepository.save(exp);
        }
        if (!stale.isEmpty()) {
            System.out.println("Auto-failed " + stale.size() + " stale running experiments before batch start");
        }

        batchControlService.start();

        Thread batchThread = new Thread(() -> {
            try {
                batchControlService.registerThread(Thread.currentThread());
                for (int techId : techniqueIds) {
                    PromptTechnique promptTechnique = promptTechniqueRepository.findById(techId).orElse(null);
                    if (promptTechnique == null) continue;

                    PromptService.Technique technique = toTechniqueEnum(promptTechnique);
                    if (technique == null) continue;

                    for (int transcriptId = 1; transcriptId <= 50; transcriptId++) {
                        batchControlService.checkControl();
                        if (request.isResume() && experimentRepository.existsCompletedExperiment(modelId, techId, transcriptId)) continue;

                        Transcript transcript = transcriptRepository.findById(transcriptId).orElse(null);
                        if (transcript == null) continue;

                        Experiment exp = new Experiment();
                        exp.setLlmModel(llmModel);
                        exp.setPromptTechnique(promptTechnique);
                        exp.setTranscript(transcript);
                        exp.setStatus("running");
                        exp.setStartedAt(LocalDateTime.now());
                        experimentRepository.save(exp);

                        try {
                            TestRunResponse result = pipelineService.runTranscriptionFile(
                                    transcriptId, modelTag, technique);
                            resultParserService.parseAndSave(
                                    result.getRawResponse(),
                                    result.getCleanedResponse(),
                                    result.isValidJson(),
                                    exp);
                            exp.setStatus("completed");
                            exp.setCompletedAt(LocalDateTime.now());
                            experimentRepository.save(exp);
                        } catch (Exception e) {
                            exp.setStatus("failed");
                            exp.setCompletedAt(LocalDateTime.now());
                            experimentRepository.save(exp);
                        }
                    }
                }
            } catch (InterruptedException e) {
                System.out.println("Batch stopped by user.");
                Thread.currentThread().interrupt();
                return;
            }
            batchControlService.done();
        });
        batchThread.start();

        int total = techniqueIds.size() * 50;
        return ResponseEntity.ok(Map.of(
                "created", total,
                "message", "Running " + total + " experiments in background"
        ));
    }

    @PostMapping("/test-run/batch")
    public ResponseEntity<String> runBatch() {

        batchControlService.start();

        List<Experiment> stale = experimentRepository.findByStatus("running");
        for (Experiment exp : stale) {
            exp.setStatus("failed");
            exp.setCompletedAt(LocalDateTime.now());
            experimentRepository.save(exp);
        }
        if (!stale.isEmpty()) {
            System.out.println("Auto-failed " + stale.size() + " stale running experiments before batch start");
        }

        List<LlmModel> allModels = llmModelRepository.findAll();
        List<PromptTechnique> allTechniques = promptTechniqueRepository.findAll();

        Thread batchThread = new Thread(() -> {
            try {
                batchControlService.registerThread(Thread.currentThread());
                for (LlmModel llmModel : allModels) {
                    for (PromptTechnique promptTechnique : allTechniques) {
                        PromptService.Technique technique = toTechniqueEnum(promptTechnique);
                        if (technique == null) continue;

                        for (int transcriptId = 1; transcriptId <= 50; transcriptId++) {
                            batchControlService.checkControl();
                            if (experimentRepository.existsCompletedExperiment(
                                    llmModel.getModelId(), promptTechnique.getTechniqueId(), transcriptId)) continue;

                            Transcript transcript = transcriptRepository.findById(transcriptId).orElse(null);
                            if (transcript == null) continue;

                            Experiment exp = new Experiment();
                            exp.setLlmModel(llmModel);
                            exp.setPromptTechnique(promptTechnique);
                            exp.setTranscript(transcript);
                            exp.setStatus("running");
                            exp.setRagEnabled(false);
                            exp.setStartedAt(LocalDateTime.now());
                            experimentRepository.save(exp);

                            try {
                                System.out.println("Running: model=" + llmModel.getModelName()
                                    + " technique=" + promptTechnique.getTechniqueName()
                                    + " transcript=" + transcriptId);

                                TestRunResponse result = pipelineService.runTranscriptionFile(
                                    transcriptId, llmModel.getModelTag(), technique);

                                resultParserService.parseAndSave(
                                    result.getRawResponse(),
                                    result.getCleanedResponse(),
                                    result.isValidJson(),
                                    exp
                                );

                                exp.setStatus("completed");
                                exp.setCompletedAt(LocalDateTime.now());
                                experimentRepository.save(exp);

                                System.out.println("Done: model=" + llmModel.getModelName()
                                    + " technique=" + promptTechnique.getTechniqueName()
                                    + " transcript=" + transcriptId
                                    + " valid=" + result.isValidJson()
                                    + " elapsed=" + result.getElapsedMillis() + "ms");

                            } catch (Exception e) {
                                exp.setStatus("failed");
                                exp.setCompletedAt(LocalDateTime.now());
                                experimentRepository.save(exp);
                                System.err.println("Failed: " + e.getMessage());
                            }
                        }
                    }
                }
                System.out.println("=== BATCH COMPLETE ===");
            } catch (InterruptedException e) {
                System.out.println("Batch stopped by user.");
                Thread.currentThread().interrupt();
                return;
            }
            batchControlService.done();
        });
        batchThread.start();

        return ResponseEntity.ok("Batch started — watch Eclipse console for progress.");
    }

    private PromptService.Technique toTechniqueEnum(PromptTechnique promptTechnique) {
        try {
            return PromptService.Technique.valueOf(
                promptTechnique.getTechniqueName().trim().toUpperCase().replaceAll("[\\s-]+", "_"));
        } catch (IllegalArgumentException e) {
            System.err.println("Unknown technique: " + promptTechnique.getTechniqueName());
            return null;
        }
    }
}