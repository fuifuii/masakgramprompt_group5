package edu.utem.ftmk.masakgramprompt.model;

import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.persistence.*;
import java.time.LocalDateTime;
import java.util.List;

@Entity
@Table(name = "experiment")
public class Experiment {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "experiment_id")
    private int experimentId;

 // RELATIONSHIP 3: Many experiments belong to ONE Transcript
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "transcript_id", nullable = false)
    private Transcript transcript;

    @Column(name = "status", nullable = false, length = 20)
    private String status = "pending";

    @Column(name = "rag_enabled", nullable = false)
    private boolean ragEnabled = false;

    @Column(name = "started_at")
    private LocalDateTime startedAt;

    @Column(name = "completed_at")
    private LocalDateTime completedAt;

    // RELATIONSHIP 1: Many experiments belong to ONE LLM Model
    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "model_id", nullable = false)
    private LlmModel llmModel;

    // RELATIONSHIP 2: Many experiments belong to ONE Prompt Technique
    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "technique_id", nullable = false)
    private PromptTechnique promptTechnique;

    @JsonIgnore
    @OneToMany(mappedBy = "experiment", fetch = FetchType.LAZY)
    private List<NutritionResult> nutritionResults;

    // Default Constructor
    public Experiment() {}

    // Getters and Setters
    public int getExperimentId() { return experimentId; }
    public void setExperimentId(int experimentId) { this.experimentId = experimentId; }

    public Transcript getTranscript() { return transcript; }
    public void setTranscript(Transcript transcript) { this.transcript = transcript; }

    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }

    public boolean isRagEnabled() { return ragEnabled; }
    public void setRagEnabled(boolean ragEnabled) { this.ragEnabled = ragEnabled; }

    public LocalDateTime getStartedAt() { return startedAt; }
    public void setStartedAt(LocalDateTime startedAt) { this.startedAt = startedAt; }

    public LocalDateTime getCompletedAt() { return completedAt; }
    public void setCompletedAt(LocalDateTime completedAt) { this.completedAt = completedAt; }

    public LlmModel getLlmModel() { return llmModel; }
    public void setLlmModel(LlmModel llmModel) { this.llmModel = llmModel; }

    public PromptTechnique getPromptTechnique() { return promptTechnique; }
    public void setPromptTechnique(PromptTechnique promptTechnique) { this.promptTechnique = promptTechnique; }

    public List<NutritionResult> getNutritionResults() { return nutritionResults; }
    public void setNutritionResults(List<NutritionResult> nutritionResults) { this.nutritionResults = nutritionResults; }
}