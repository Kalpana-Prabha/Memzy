package com.memeverse.service;

import com.memeverse.dao.BattleDAO;
import com.memeverse.model.CampusBattle;

import java.sql.SQLException;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

public class BattleService {
    private final BattleDAO battleDAO = new BattleDAO();

    public List<CampusBattle> listForCampus(String campusDomain) throws SQLException {
        return battleDAO.findByCampus(campusDomain);
    }

    public Optional<CampusBattle> getBattle(int id, Integer voterId) throws SQLException {
        Optional<CampusBattle> battle = battleDAO.findById(id);
        if (battle.isPresent() && voterId != null) {
            battle.get().setEntries(battleDAO.findEntries(id, voterId));
        }
        return battle;
    }

    public int createBattle(String title, String theme, String campusDomain, int creatorId,
                            LocalDateTime starts, LocalDateTime ends) throws SQLException {
        CampusBattle battle = new CampusBattle();
        battle.setTitle(title);
        battle.setTheme(theme);
        battle.setCampusDomain(campusDomain);
        battle.setCreatedBy(creatorId);
        battle.setStartsAt(starts);
        battle.setEndsAt(ends);
        LocalDateTime now = LocalDateTime.now();
        if (starts.isAfter(now)) {
            battle.setStatus(CampusBattle.Status.UPCOMING);
        } else if (ends.isAfter(now)) {
            battle.setStatus(CampusBattle.Status.ACTIVE);
        } else {
            battle.setStatus(CampusBattle.Status.ENDED);
        }
        return battleDAO.create(battle);
    }

    public void enter(int battleId, int memeId, int userId) throws SQLException {
        battleDAO.enterBattle(battleId, memeId, userId);
    }

    public boolean vote(int battleId, int entryId, int voterId) throws SQLException {
        return battleDAO.vote(battleId, entryId, voterId);
    }
}
