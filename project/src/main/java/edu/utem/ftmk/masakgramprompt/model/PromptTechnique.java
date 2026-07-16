package edu.utem.ftmk.masakgramprompt.model;

import jakarta.persistence.*;

@Entity
@Table(name = "prompt_technique")
public class PromptTechnique {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "technique_id")
    private int techniqueId;

    @Column(name = "technique_name", nullable = false, length = 50)
    private String techniqueName;

    @Column(name = "system_prompt_path", nullable = false, length = 255)
    private String systemPromptPath;

    @Column(name = "user_prompt_path", nullable = false, length = 255)
    private String userPromptPath;

    @Column(name = "version", length = 10)
    private String version;

    @Column(name = "description", columnDefinition = "TEXT")
    private String description;

    // Default Constructor
    public PromptTechnique() {}

    // Getters and Setters
    public int getTechniqueId() { return techniqueId; }
    public void setTechniqueId(int techniqueId) { this.techniqueId = techniqueId; }

    public String getTechniqueName() { return techniqueName; }
    public void setTechniqueName(String techniqueName) { this.techniqueName = techniqueName; }

    public String getSystemPromptPath() { return systemPromptPath; }
    public void setSystemPromptPath(String systemPromptPath) { this.systemPromptPath = systemPromptPath; }

    public String getUserPromptPath() { return userPromptPath; }
    public void setUserPromptPath(String userPromptPath) { this.userPromptPath = userPromptPath; }

    public String getVersion() { return version; }
    public void setVersion(String version) { this.version = version; }

    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }
}