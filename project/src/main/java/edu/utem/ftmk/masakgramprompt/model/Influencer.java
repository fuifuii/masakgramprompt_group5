package edu.utem.ftmk.masakgramprompt.model;

import jakarta.persistence.*;

@Entity
@Table(name = "influencer")
public class Influencer {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "influencer_id")
    private int influencerId;

    @Column(name = "handle", nullable = false, length = 100)
    private String handle;

    @Column(name = "platform", nullable = false, length = 50)
    private String platform;

    @Column(name = "follower_count")
    private Integer followerCount; // Using Integer so it can be null if unknown

    @Column(name = "profile_url", length = 255)
    private String profileUrl;

    // Default Constructor
    public Influencer() {}

    // Getters and Setters
    public int getInfluencerId() { return influencerId; }
    public void setInfluencerId(int influencerId) { this.influencerId = influencerId; }

    public String getHandle() { return handle; }
    public void setHandle(String handle) { this.handle = handle; }

    public String getPlatform() { return platform; }
    public void setPlatform(String platform) { this.platform = platform; }

    public Integer getFollowerCount() { return followerCount; }
    public void setFollowerCount(Integer followerCount) { this.followerCount = followerCount; }

    public String getProfileUrl() { return profileUrl; }
    public void setProfileUrl(String profileUrl) { this.profileUrl = profileUrl; }
}