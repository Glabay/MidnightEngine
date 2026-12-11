package dev.midnightcoder.cache.editors;

import dev.midnightcoder.cache.CacheManager;
import dev.midnightcoder.cache.model.SkillResourceDefinition;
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
public class SkillResourceEditor implements Editor {
    private final VBox root = new VBox(10);

    public SkillResourceEditor(SkillResourceDefinition def, CacheManager cacheManager) {
        root.setPadding(new Insets(10));
        root.getChildren().addAll(
            new Label("Editing Skill Resource ID: " + def.getId()),
            new Label("A gatherable object: what it gives, who can gather it and how it depletes."),
            EditorFields.reference("Object ID", def.getObjectId(), EditorFields.objectName(cacheManager), def::setObjectId),
            EditorFields.choice("Skill", EditorFields.SKILLS, def.getSkill(), def::setSkill),
            EditorFields.integer("Level required", def.getLevelRequired(), def::setLevelRequired),
            EditorFields.integer("Experience", def.getExperience(), def::setExperience),
            EditorFields.reference("Product item ID", def.getProductItemId(), EditorFields.itemName(cacheManager), def::setProductItemId),
            EditorFields.integer("Depletion chance (0-100%)", def.getDepletionChance(), def::setDepletionChance),
            EditorFields.integer("Respawn (game ticks, 600ms)", def.getRespawnTicks(), def::setRespawnTicks),
            EditorFields.reference("Depleted object ID (-1 = remove)", def.getDepletedObjectId(), EditorFields.objectName(cacheManager), def::setDepletedObjectId)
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
