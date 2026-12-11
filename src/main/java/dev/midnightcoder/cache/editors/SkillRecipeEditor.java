package dev.midnightcoder.cache.editors;

import dev.midnightcoder.cache.CacheManager;
import dev.midnightcoder.cache.model.SkillRecipeDefinition;
import javafx.geometry.Insets;
import javafx.scene.Node;
import javafx.scene.control.Label;
import javafx.scene.layout.VBox;

/**
 * @author Glabay | The Midnight Coder
 * @project MidnightRPG
 * @social Discord: Glabay
 * @website <a href="https://midnightcoder.dev">Midnight Coder</a>
 * @since 2026-12-11
 */
public class SkillRecipeEditor implements Editor {
    private final VBox root = new VBox(10);

    public SkillRecipeEditor(SkillRecipeDefinition def, CacheManager cacheManager) {
        var items = EditorFields.itemName(cacheManager);
        root.setPadding(new Insets(10));
        root.getChildren().addAll(
            new Label("Editing Skill Recipe ID: " + def.getId()),
            new Label("Turns input items into an output, at a station (cooking, smelting, smithing) or anywhere (fletching, crafting)."),
            EditorFields.choice("Skill", EditorFields.SKILLS, def.getSkill(), def::setSkill),
            EditorFields.reference("Station object ID (-1 = anywhere)", def.getStationObjectId(), EditorFields.objectName(cacheManager), def::setStationObjectId),
            EditorFields.reference("Input item ID", def.getInputItemId(), items, def::setInputItemId),
            EditorFields.integer("Input amount", def.getInputAmount(), def::setInputAmount),
            EditorFields.reference("Secondary item ID (-1 = none)", def.getSecondaryItemId(), items, def::setSecondaryItemId),
            EditorFields.integer("Secondary amount", def.getSecondaryAmount(), def::setSecondaryAmount),
            EditorFields.reference("Tool item ID, kept (-1 = none)", def.getToolItemId(), items, def::setToolItemId),
            EditorFields.reference("Output item ID", def.getOutputItemId(), items, def::setOutputItemId),
            EditorFields.integer("Output amount", def.getOutputAmount(), def::setOutputAmount),
            EditorFields.reference("Fail item ID (-1 = never fails)", def.getFailItemId(), items, def::setFailItemId),
            EditorFields.integer("Level required", def.getLevelRequired(), def::setLevelRequired),
            EditorFields.integer("No-fail level", def.getNoFailLevel(), def::setNoFailLevel),
            EditorFields.integer("Experience", def.getExperience(), def::setExperience)
        );
    }

    @Override
    public Node getView() {
        return root;
    }

    @Override
    public void save() {
    }
}
