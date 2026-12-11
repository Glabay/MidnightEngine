package dev.midnightcoder.cache.editors;

import dev.midnightcoder.cache.CacheManager;
import dev.midnightcoder.cache.model.SkillToolDefinition;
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
public class SkillToolEditor implements Editor {
    private final VBox root = new VBox(10);

    public SkillToolEditor(SkillToolDefinition def, CacheManager cacheManager) {
        root.setPadding(new Insets(10));
        root.getChildren().addAll(
            new Label("Editing Skill Tool ID: " + def.getId()),
            new Label("An item that lets a player gather with a skill; higher power gathers faster."),
            EditorFields.reference("Item ID", def.getItemId(), EditorFields.itemName(cacheManager), def::setItemId),
            EditorFields.choice("Skill", EditorFields.SKILLS, def.getSkill(), def::setSkill),
            EditorFields.integer("Power", def.getPower(), def::setPower),
            EditorFields.integer("Level required", def.getLevelRequired(), def::setLevelRequired)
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
