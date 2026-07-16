package edu.utem.ftmk.masakgramprompt.model;

import jakarta.persistence.*;
import java.time.LocalDate;

@Entity
@Table(name = "reel")
public class Reel {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "reel_id")
    private int reelId;

    // RELATIONSHIP: Many Reels belong to ONE Influencer
    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "influencer_id", nullable = false)
    private Influencer influencer;

    @Column(name = "reel_id_instagram", nullable = false, length = 50)
    private String reelIdInstagram;

    @Column(name = "url", nullable = false, length = 255)
    private String url;

    @Column(name = "duration_seconds", nullable = false)
    private int durationSeconds;

    @Column(name = "published_date")
    private LocalDate publishedDate;

    @Column(name = "description", columnDefinition = "TEXT")
    private String description;

    // Default Constructor
    public Reel() {}

    // Getters and Setters
    public int getReelId() { return reelId; }
    public void setReelId(int reelId) { this.reelId = reelId; }

    public Influencer getInfluencer() { return influencer; }
    public void setInfluencer(Influencer influencer) { this.influencer = influencer; }

    public String getReelIdInstagram() { return reelIdInstagram; }
    public void setReelIdInstagram(String reelIdInstagram) { this.reelIdInstagram = reelIdInstagram; }

    public String getUrl() { return url; }
    public void setUrl(String url) { this.url = url; }

    public int getDurationSeconds() { return durationSeconds; }
    public void setDurationSeconds(int durationSeconds) { this.durationSeconds = durationSeconds; }

    public LocalDate getPublishedDate() { return publishedDate; }
    public void setPublishedDate(LocalDate publishedDate) { this.publishedDate = publishedDate; }

    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }
}