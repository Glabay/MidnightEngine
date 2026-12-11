package dev.midnightcoder.cache.editors;

import dev.midnightcoder.cache.CacheManager;
import dev.midnightcoder.cache.model.FireLogDefinition;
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
public class FireLogEditor implements Editor {
    private final VBox root = new VBox(10);

    public FireLogEditor(FireLogDefinition def, CacheManager cacheManager) {
        root.setPadding(new Insets(10));
        root.getChildren().addAll(
            new Label("Editing Fire Log ID: " + def.getId()),
            new Label("A log the player can light with a firemaking tool, or add to a burning fire."),
            EditorFields.reference("Log item ID", def.getItemId(), EditorFields.itemName(cacheManager), def::setItemId),
            EditorFields.integer("Firemaking level required", def.getLevelRequired(), def::setLevelRequired),
            EditorFields.integer("Experience", def.getExperience(), def::setExperience),
            EditorFields.integer("Burn time (game ticks)", def.getBurnTicks(), def::setBurnTicks),
            EditorFields.reference("Fire object ID", def.getFireObjectId(), EditorFields.objectName(cacheManager), def::setFireObjectId)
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
