package edu.utem.ftmk.masakgramprompt.controller;

import edu.utem.ftmk.masakgramprompt.model.LlmModel;
import edu.utem.ftmk.masakgramprompt.model.PromptTechnique;
import edu.utem.ftmk.masakgramprompt.repository.LlmModelRepository;
import edu.utem.ftmk.masakgramprompt.repository.PromptTechniqueRepository;
import edu.utem.ftmk.masakgramprompt.service.DataRepairService;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/settings")
public class SettingsController {

    @Value("${ollama.base-url:http://localhost:11434}")
    private String ollamaBaseUrl;

    private final DataRepairService dataRepairService;
    private final LlmModelRepository llmModelRepository;
    private final PromptTechniqueRepository promptTechniqueRepository;

    public SettingsController(DataRepairService dataRepairService,
                              LlmModelRepository llmModelRepository,
                              PromptTechniqueRepository promptTechniqueRepository) {
        this.dataRepairService = dataRepairService;
        this.llmModelRepository = llmModelRepository;
        this.promptTechniqueRepository = promptTechniqueRepository;
    }

    @GetMapping("/config")
    public Map<String, String> getConfig() {
        return Map.of("ollamaBaseUrl", ollamaBaseUrl);
    }

    @PutMapping("/config")
    public ResponseEntity<Map<String, String>> updateConfig(@RequestBody Map<String, String> body) {
        String newUrl = body.get("ollamaBaseUrl");
        if (newUrl != null && !newUrl.isBlank()) {
            ollamaBaseUrl = newUrl;
            System.setProperty("ollama.base-url", newUrl);
            return ResponseEntity.ok(Map.of("ollamaBaseUrl", ollamaBaseUrl, "status", "updated"));
        }
        return ResponseEntity.badRequest().body(Map.of("status", "error", "message", "ollamaBaseUrl is required"));
    }

    @GetMapping("/models")
    public List<LlmModel> getModels() {
        return llmModelRepository.findAll();
    }

    @GetMapping("/techniques")
    public List<PromptTechnique> getTechniques() {
        return promptTechniqueRepository.findAll();
    }

    @PostMapping("/repair-nutrition-data")
    public ResponseEntity<Map<String, Object>> repairNutritionData() {
        int repaired = dataRepairService.repairNullNutritionData();
        return ResponseEntity.ok(Map.of(
            "repaired", repaired,
            "message", "Repaired " + repaired + " nutrition results"
        ));
    }
}