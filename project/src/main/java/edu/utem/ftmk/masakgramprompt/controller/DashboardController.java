package edu.utem.ftmk.masakgramprompt.controller;

import edu.utem.ftmk.masakgramprompt.dto.*;
import edu.utem.ftmk.masakgramprompt.model.Experiment;
import edu.utem.ftmk.masakgramprompt.model.IngredientResult;
import edu.utem.ftmk.masakgramprompt.model.NutritionResult;
import edu.utem.ftmk.masakgramprompt.service.DashboardService;
import edu.utem.ftmk.masakgramprompt.service.HallucinationDetectionService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.io.ByteArrayOutputStream;
import java.io.OutputStreamWriter;
import java.nio.charset.StandardCharsets;
import java.util.List;
import java.util.Optional;

import org.springframework.web.bind.annotation.RequestParam;

@RestController
@RequestMapping("/api")
public class DashboardController {

    @Autowired
    private DashboardService dashboardService;

    @Autowired
    private HallucinationDetectionService hallucinationDetectionService;

    @GetMapping("/dashboard/summary")
    public DashboardSummary getSummary() {
        return dashboardService.getSummary();
    }

    @GetMapping("/dashboard/performance-matrix")
    public List<PerformanceMatrixRow> getPerformanceMatrix() {
        return dashboardService.getPerformanceMatrix();
    }

    @GetMapping("/experiments/detail")
    public List<ExperimentListItem> getExperimentList() {
        return dashboardService.getExperimentList();
    }

    @GetMapping("/experiments/detail-paged")
    public PaginatedResponse<ExperimentListItem> getExperimentListPaged(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "50") int size) {
        return dashboardService.getExperimentListPaged(page, size);
    }

    @GetMapping("/experiments/{id}/detail")
    public ResponseEntity<ExperimentDetail> getExperimentDetail(@PathVariable int id) {
        Optional<ExperimentDetail> detail = dashboardService.getExperimentDetail(id);
        return detail.map(ResponseEntity::ok).orElse(ResponseEntity.notFound().build());
    }

    @PostMapping("/hallucination/detect")
    public HallucinationDetectionService.DetectionResult detectHallucinations() {
        return hallucinationDetectionService.detectAll();
    }

    @GetMapping("/hallucination/report")
    public HallucinationReport getHallucinationReport() {
        return dashboardService.getHallucinationReport();
    }

    @GetMapping("/export/experiments")
    public ResponseEntity<byte[]> exportExperimentsCsv() {
        List<ExperimentListItem> items = dashboardService.getExperimentList();
        try (ByteArrayOutputStream baos = new ByteArrayOutputStream();
             OutputStreamWriter writer = new OutputStreamWriter(baos, StandardCharsets.UTF_8)) {

            writer.write('\ufeff'); // BOM for Excel
            writer.write("Experiment ID,Model,Technique,Transcript ID,Reel No,Reel Description,RAG,Status,JSON Valid,Hallucinated Count,Started At,Completed At\n");

            for (ExperimentListItem item : items) {
                writer.write(String.format("%d,%s,%s,%d,%d,\"%s\",%s,%s,%s,%d,%s,%s\n",
                        item.getExperimentId(),
                        csvEscape(item.getModelName()),
                        csvEscape(item.getTechniqueName()),
                        item.getTranscriptId(),
                        item.getReelNo(),
                        csvEscape(item.getReelDescription()),
                        item.isRagEnabled() ? "Yes" : "No",
                        item.getStatus(),
                        item.getJsonValid() == null ? "N/A" : (item.getJsonValid() ? "Valid" : "Invalid"),
                        item.getHallucinatedCount(),
                        item.getStartedAt() != null ? item.getStartedAt().toString() : "",
                        item.getCompletedAt() != null ? item.getCompletedAt().toString() : ""));
            }
            writer.flush();

            HttpHeaders headers = new HttpHeaders();
            headers.setContentType(MediaType.parseMediaType("text/csv"));
            headers.setContentDispositionFormData("attachment", "experiments_export.csv");
            return ResponseEntity.ok().headers(headers).body(baos.toByteArray());
        } catch (Exception e) {
            return ResponseEntity.internalServerError().build();
        }
    }

    private String csvEscape(String value) {
        if (value == null) return "";
        if (value.contains(",") || value.contains("\"") || value.contains("\n")) {
            return value.replace("\"", "\"\"");
        }
        return value;
    }
}
