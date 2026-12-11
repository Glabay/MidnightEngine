package dev.midnightcoder.cache.editors;

import dev.midnightcoder.cache.CacheManager;
import dev.midnightcoder.cache.model.NpcDropDefinition;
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
public class NpcDropEditor implements Editor {
    private final VBox root = new VBox(10);

    public NpcDropEditor(NpcDropDefinition def, CacheManager cacheManager) {
        root.setPadding(new Insets(10));
        root.getChildren().addAll(
            new Label("Editing NPC Drop ID: " + def.getId()),
            new Label("ALWAYS drops on every kill. Otherwise one rarity is rolled per kill (Common most likely,"
                + " Ultra least), then one item of that rarity by weight."),
            EditorFields.reference("NPC ID", def.getNpcId(), EditorFields.npcName(cacheManager), def::setNpcId),
            EditorFields.reference("Item ID", def.getItemId(), EditorFields.itemName(cacheManager), def::setItemId),
            EditorFields.choice("Rarity", EditorFields.DROP_RARITIES, def.getRarity(), def::setRarity),
            EditorFields.integer("Minimum amount", def.getMinAmount(), def::setMinAmount),
            EditorFields.integer("Maximum amount", def.getMaxAmount(), def::setMaxAmount),
            EditorFields.integer("Weight within rarity", def.getWeight(), def::setWeight)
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
