package com.memeverse.service;

import com.memeverse.dao.*;
import com.memeverse.model.Comment;
import com.memeverse.model.Meme;
import com.memeverse.model.MemeTemplate;
import com.memeverse.model.ReactionType;

import java.sql.SQLException;
import java.util.List;
import java.util.Optional;

public class MemeService {
    private final MemeDAO memeDAO = new MemeDAO();
    private final TemplateDAO templateDAO = new TemplateDAO();
    private final FriendshipDAO friendshipDAO = new FriendshipDAO();
    private final ReactionDAO reactionDAO = new ReactionDAO();
    private final CommentDAO commentDAO = new CommentDAO();

    public List<Meme> getFriendsFeed(int userId, int limit) throws SQLException {
        List<Integer> friendIds = friendshipDAO.findAcceptedFriendIds(userId);
        return memeDAO.findFriendsFeed(userId, friendIds, limit);
    }

    public List<Meme> getCampusTrending(String campusDomain, int viewerId, int limit) throws SQLException {
        return memeDAO.findCampusTrending(campusDomain, limit, viewerId);
    }

    public Optional<Meme> getMeme(int memeId, Integer viewerId) throws SQLException {
        return memeDAO.findById(memeId, viewerId);
    }

    public int createMeme(Meme meme) throws SQLException {
        Optional<MemeTemplate> template = templateDAO.findById(meme.getTemplateId());
        if (template.isEmpty()) throw new IllegalArgumentException("Invalid template");
        int id = memeDAO.create(meme);
        templateDAO.incrementUseCount(meme.getTemplateId());
        return id;
    }

    public void react(int memeId, int userId, ReactionType type) throws SQLException {
        reactionDAO.upsert(memeId, userId, type);
    }

    public void removeReaction(int memeId, int userId) throws SQLException {
        reactionDAO.remove(memeId, userId);
    }

    public void addComment(int memeId, int userId, String body) throws SQLException {
        if (body == null || body.isBlank()) throw new IllegalArgumentException("Comment cannot be empty");
        commentDAO.create(memeId, userId, body.trim());
    }

    public List<Comment> getComments(int memeId) throws SQLException {
        return commentDAO.findByMeme(memeId);
    }
}
