package edu.utem.ftmk.masakgramprompt.dto;

import java.util.List;

public class RunSelectedRequest {

    private int modelId;
    private List<Integer> techniqueIds;
    private boolean resume = true;

    public RunSelectedRequest() {}

    public int getModelId() { return modelId; }
    public void setModelId(int modelId) { this.modelId = modelId; }

    public List<Integer> getTechniqueIds() { return techniqueIds; }
    public void setTechniqueIds(List<Integer> techniqueIds) { this.techniqueIds = techniqueIds; }

    public boolean isResume() { return resume; }
    public void setResume(boolean resume) { this.resume = resume; }
}
