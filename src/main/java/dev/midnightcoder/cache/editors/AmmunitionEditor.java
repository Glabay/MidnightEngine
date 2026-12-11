package dev.midnightcoder.cache.editors;

import dev.midnightcoder.cache.CacheManager;
import dev.midnightcoder.cache.model.AmmunitionDefinition;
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
public class AmmunitionEditor implements Editor {
    private final VBox root = new VBox(10);

    public AmmunitionEditor(AmmunitionDefinition def, CacheManager cacheManager) {
        root.setPadding(new Insets(10));
        root.getChildren().addAll(
            new Label("Editing Ammunition ID: " + def.getId()),
            EditorFields.reference("Item ID", def.getItemId(), EditorFields.itemName(cacheManager), def::setItemId),
            EditorFields.integer("Ranged strength", def.getRangedStrength(), def::setRangedStrength),
            EditorFields.reference("Projectile texture ID", def.getProjectileTextureId(), EditorFields.textureName(cacheManager), def::setProjectileTextureId)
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
