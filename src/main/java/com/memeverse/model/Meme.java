package com.memeverse.model;

import java.time.LocalDateTime;
import java.util.EnumMap;
import java.util.Map;

public class Meme {
    private int id;
    private int userId;
    private String authorUsername;
    private String authorDisplayName;
    private int templateId;
    private String templateTitle;
    private String imageFilename;
    private String topText;
    private String bottomText;
    private String caption;
    private Integer parentMemeId;
    private String parentAuthorUsername;
    private LocalDateTime createdAt;
    private Map<ReactionType, Integer> reactionCounts = new EnumMap<>(ReactionType.class);
    private ReactionType userReaction;
    private int commentCount;

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }

    public int getUserId() { return userId; }
    public void setUserId(int userId) { this.userId = userId; }

    public String getAuthorUsername() { return authorUsername; }
    public void setAuthorUsername(String authorUsername) { this.authorUsername = authorUsername; }

    public String getAuthorDisplayName() { return authorDisplayName; }
    public void setAuthorDisplayName(String authorDisplayName) { this.authorDisplayName = authorDisplayName; }

    public int getTemplateId() { return templateId; }
    public void setTemplateId(int templateId) { this.templateId = templateId; }

    public String getTemplateTitle() { return templateTitle; }
    public void setTemplateTitle(String templateTitle) { this.templateTitle = templateTitle; }

    public String getImageFilename() { return imageFilename; }
    public void setImageFilename(String imageFilename) { this.imageFilename = imageFilename; }

    public String getTopText() { return topText; }
    public void setTopText(String topText) { this.topText = topText; }

    public String getBottomText() { return bottomText; }
    public void setBottomText(String bottomText) { this.bottomText = bottomText; }

    public String getCaption() { return caption; }
    public void setCaption(String caption) { this.caption = caption; }

    public Integer getParentMemeId() { return parentMemeId; }
    public void setParentMemeId(Integer parentMemeId) { this.parentMemeId = parentMemeId; }

    public String getParentAuthorUsername() { return parentAuthorUsername; }
    public void setParentAuthorUsername(String parentAuthorUsername) { this.parentAuthorUsername = parentAuthorUsername; }

    public LocalDateTime getCreatedAt() { return createdAt; }
    public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }

    public Map<ReactionType, Integer> getReactionCounts() { return reactionCounts; }
    public void setReactionCounts(Map<ReactionType, Integer> reactionCounts) { this.reactionCounts = reactionCounts; }

    public ReactionType getUserReaction() { return userReaction; }
    public void setUserReaction(ReactionType userReaction) { this.userReaction = userReaction; }

    public int getCommentCount() { return commentCount; }
    public void setCommentCount(int commentCount) { this.commentCount = commentCount; }

    public int totalReactions() {
        return reactionCounts.values().stream().mapToInt(Integer::intValue).sum();
    }

    /** JSP-friendly: look up count by reaction name string (e.g. "FIRE"). */
    public int getReactionCount(String typeName) {
        try {
            return reactionCounts.getOrDefault(ReactionType.valueOf(typeName), 0);
        } catch (IllegalArgumentException e) {
            return 0;
        }
    }

    public boolean isUserReaction(String typeName) {
        return userReaction != null && userReaction.name().equals(typeName);
    }
}
