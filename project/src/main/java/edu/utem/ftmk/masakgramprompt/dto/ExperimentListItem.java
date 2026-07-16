package edu.utem.ftmk.masakgramprompt.dto;

import java.time.LocalDateTime;

public class ExperimentListItem {

    private int experimentId;
    private String modelName;
    private String techniqueName;
    private int transcriptId;
    private int reelNo;
    private String reelDescription;
    private boolean ragEnabled;
    private String status;
    private Boolean jsonValid;
    private LocalDateTime startedAt;
    private LocalDateTime completedAt;
    private long hallucinatedCount;

    public ExperimentListItem() {}

    public int getExperimentId() { return experimentId; }
    public void setExperimentId(int experimentId) { this.experimentId = experimentId; }

    public String getModelName() { return modelName; }
    public void setModelName(String modelName) { this.modelName = modelName; }

    public String getTechniqueName() { return techniqueName; }
    public void setTechniqueName(String techniqueName) { this.techniqueName = techniqueName; }

    public int getTranscriptId() { return transcriptId; }
    public void setTranscriptId(int transcriptId) { this.transcriptId = transcriptId; }

    public int getReelNo() { return reelNo; }
    public void setReelNo(int reelNo) { this.reelNo = reelNo; }

    public String getReelDescription() { return reelDescription; }
    public void setReelDescription(String reelDescription) { this.reelDescription = reelDescription; }

    public boolean isRagEnabled() { return ragEnabled; }
    public void setRagEnabled(boolean ragEnabled) { this.ragEnabled = ragEnabled; }

    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }

    public Boolean getJsonValid() { return jsonValid; }
    public void setJsonValid(Boolean jsonValid) { this.jsonValid = jsonValid; }

    public LocalDateTime getStartedAt() { return startedAt; }
    public void setStartedAt(LocalDateTime startedAt) { this.startedAt = startedAt; }

    public LocalDateTime getCompletedAt() { return completedAt; }
    public void setCompletedAt(LocalDateTime completedAt) { this.completedAt = completedAt; }

    public long getHallucinatedCount() { return hallucinatedCount; }
    public void setHallucinatedCount(long hallucinatedCount) { this.hallucinatedCount = hallucinatedCount; }
}
