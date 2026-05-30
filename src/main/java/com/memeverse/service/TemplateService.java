package com.memeverse.service;

import com.memeverse.dao.TemplateDAO;
import com.memeverse.model.MemeTemplate;

import java.sql.SQLException;
import java.util.List;
import java.util.Optional;

public class TemplateService {
    private final TemplateDAO templateDAO = new TemplateDAO();

    public List<MemeTemplate> listTemplates(String search) throws SQLException {
        return templateDAO.findAll(search);
    }

    public Optional<MemeTemplate> getTemplate(int id) throws SQLException {
        return templateDAO.findById(id);
    }

    public int uploadTemplate(MemeTemplate template) throws SQLException {
        return templateDAO.create(template);
    }
}
