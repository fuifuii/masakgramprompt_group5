package edu.utem.ftmk.masakgramprompt.model;

import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.persistence.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "transcript")
public class Transcript {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "transcript_id")
    private int transcriptId;

    // RELATIONSHIP: Transcript belongs to ONE Reel
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "reel_id", nullable = false)
    private Reel reel;

    // RELATIONSHIP: Transcript belongs to ONE AudioFile
    @JsonIgnore
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "audio_id", nullable = false)
    private AudioFile audioFile;

    @Column(name = "file_name", nullable = false, length = 200)
    private String fileName;

    @Column(name = "file_path", nullable = false, length = 500)
    private String filePath;
    
    // Adding the missing language tag mentioned in Section 5.3a of your spec
    @Column(name = "language_tag", length = 20)
    private String languageTag; 

    @Column(name = "file_format", nullable = false, length = 10)
    private String fileFormat;

    @Column(name = "audio_transcript_consistent")
    private Boolean audioTranscriptConsistent;

    // Default Constructor
    public Transcript() {}

    // Getters and Setters
    public int getTranscriptId() { return transcriptId; }
    public void setTranscriptId(int transcriptId) { this.transcriptId = transcriptId; }

    public Reel getReel() { return reel; }
    public void setReel(Reel reel) { this.reel = reel; }

    public AudioFile getAudioFile() { return audioFile; }
    public void setAudioFile(AudioFile audioFile) { this.audioFile = audioFile; }

    public String getFileName() { return fileName; }
    public void setFileName(String fileName) { this.fileName = fileName; }

    public String getFilePath() { return filePath; }
    public void setFilePath(String filePath) { this.filePath = filePath; }

    public String getLanguageTag() { return languageTag; }
    public void setLanguageTag(String languageTag) { this.languageTag = languageTag; }

    public String getFileFormat() { return fileFormat; }
    public void setFileFormat(String fileFormat) { this.fileFormat = fileFormat; }

    public Boolean getAudioTranscriptConsistent() { return audioTranscriptConsistent; }
    public void setAudioTranscriptConsistent(Boolean audioTranscriptConsistent) { this.audioTranscriptConsistent = audioTranscriptConsistent; }
}