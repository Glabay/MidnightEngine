package dev.midnightcoder.cache.editors;

import dev.midnightcoder.cache.CacheManager;
import dev.midnightcoder.cache.model.SpellDefinition;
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
public class SpellEditor implements Editor {
    private final VBox root = new VBox(10);

    public SpellEditor(SpellDefinition def, CacheManager cacheManager) {
        root.setPadding(new Insets(10));
        root.getChildren().addAll(
            new Label("Editing Spell ID: " + def.getId()),
            EditorFields.text("Name", def.getName(), def::setName),
            EditorFields.integer("Magic level required", def.getLevelRequired(), def::setLevelRequired),
            EditorFields.integer("Base experience", def.getExperience(), def::setExperience),
            EditorFields.integer("Max hit", def.getMaxHit(), def::setMaxHit),
            EditorFields.integer("Attack range (tiles)", def.getAttackRange(), def::setAttackRange),
            EditorFields.reference("Projectile texture ID", def.getProjectileTextureId(), EditorFields.textureName(cacheManager), def::setProjectileTextureId),
            EditorFields.validatedText("Rune costs (itemId:amount,itemId:amount)", def.getRuneCosts(), SpellDefinition::isValidRuneCosts, def::setRuneCosts)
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
