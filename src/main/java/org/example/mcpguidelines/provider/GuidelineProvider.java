package org.example.mcpguidelines.provider;

import org.example.mcpguidelines.model.Guideline;

import java.util.List;
import java.util.Optional;

public interface GuidelineProvider {

    String getSourceName();

    List<Guideline> getAllGuidelines();

    Optional<Guideline> getGuideline(String category, String id);

    List<String> getCategories();
}
