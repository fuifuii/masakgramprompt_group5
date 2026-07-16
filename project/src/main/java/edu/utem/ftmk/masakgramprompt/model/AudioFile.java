package edu.utem.ftmk.masakgramprompt.model;

import jakarta.persistence.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "audio_file")
public class AudioFile {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "audio_id")
    private int audioId;

    // RELATIONSHIP: Audio belongs to ONE Reel
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "reel_id", nullable = false)
    private Reel reel;

    @Column(name = "file_name", nullable = false, length = 200)
    private String fileName;

    @Column(name = "file_path", nullable = false, length = 500)
    private String filePath;

    @Column(name = "file_created_at")
    private LocalDateTime fileCreatedAt;

    @Column(name = "file_size_bytes")
    private Long fileSizeBytes;

    @Column(name = "file_format", nullable = false, length = 10)
    private String fileFormat;

    @Column(name = "reel_audio_consistent")
    private Boolean reelAudioConsistent;

    // Default Constructor
    public AudioFile() {}

    // Getters and Setters
    public int getAudioId() { return audioId; }
    public void setAudioId(int audioId) { this.audioId = audioId; }

    public Reel getReel() { return reel; }
    public void setReel(Reel reel) { this.reel = reel; }

    public String getFileName() { return fileName; }
    public void setFileName(String fileName) { this.fileName = fileName; }

    public String getFilePath() { return filePath; }
    public void setFilePath(String filePath) { this.filePath = filePath; }

    public LocalDateTime getFileCreatedAt() { return fileCreatedAt; }
    public void setFileCreatedAt(LocalDateTime fileCreatedAt) { this.fileCreatedAt = fileCreatedAt; }

    public Long getFileSizeBytes() { return fileSizeBytes; }
    public void setFileSizeBytes(Long fileSizeBytes) { this.fileSizeBytes = fileSizeBytes; }

    public String getFileFormat() { return fileFormat; }
    public void setFileFormat(String fileFormat) { this.fileFormat = fileFormat; }

    public Boolean getReelAudioConsistent() { return reelAudioConsistent; }
    public void setReelAudioConsistent(Boolean reelAudioConsistent) { this.reelAudioConsistent = reelAudioConsistent; }
}