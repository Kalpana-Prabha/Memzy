package com.memeverse.model;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

public class CampusBattle {
    public enum Status { UPCOMING, ACTIVE, ENDED }

    private int id;
    private String title;
    private String theme;
    private String campusDomain;
    private int createdBy;
    private String creatorUsername;
    private LocalDateTime startsAt;
    private LocalDateTime endsAt;
    private Status status;
    private LocalDateTime createdAt;
    private List<BattleEntry> entries = new ArrayList<>();

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }

    public String getTitle() { return title; }
    public void setTitle(String title) { this.title = title; }

    public String getTheme() { return theme; }
    public void setTheme(String theme) { this.theme = theme; }

    public String getCampusDomain() { return campusDomain; }
    public void setCampusDomain(String campusDomain) { this.campusDomain = campusDomain; }

    public int getCreatedBy() { return createdBy; }
    public void setCreatedBy(int createdBy) { this.createdBy = createdBy; }

    public String getCreatorUsername() { return creatorUsername; }
    public void setCreatorUsername(String creatorUsername) { this.creatorUsername = creatorUsername; }

    public LocalDateTime getStartsAt() { return startsAt; }
    public void setStartsAt(LocalDateTime startsAt) { this.startsAt = startsAt; }

    public LocalDateTime getEndsAt() { return endsAt; }
    public void setEndsAt(LocalDateTime endsAt) { this.endsAt = endsAt; }

    public Status getStatus() { return status; }
    public void setStatus(Status status) { this.status = status; }

    public LocalDateTime getCreatedAt() { return createdAt; }
    public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }

    public List<BattleEntry> getEntries() { return entries; }
    public void setEntries(List<BattleEntry> entries) { this.entries = entries; }

    public static class BattleEntry {
        private int id;
        private int battleId;
        private int memeId;
        private int userId;
        private String username;
        private String imageFilename;
        private int voteCount;
        private boolean votedByCurrentUser;

        public int getId() { return id; }
        public void setId(int id) { this.id = id; }

        public int getBattleId() { return battleId; }
        public void setBattleId(int battleId) { this.battleId = battleId; }

        public int getMemeId() { return memeId; }
        public void setMemeId(int memeId) { this.memeId = memeId; }

        public int getUserId() { return userId; }
        public void setUserId(int userId) { this.userId = userId; }

        public String getUsername() { return username; }
        public void setUsername(String username) { this.username = username; }

        public String getImageFilename() { return imageFilename; }
        public void setImageFilename(String imageFilename) { this.imageFilename = imageFilename; }

        public int getVoteCount() { return voteCount; }
        public void setVoteCount(int voteCount) { this.voteCount = voteCount; }

        public boolean isVotedByCurrentUser() { return votedByCurrentUser; }
        public void setVotedByCurrentUser(boolean votedByCurrentUser) { this.votedByCurrentUser = votedByCurrentUser; }
    }
}
