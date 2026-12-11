package dev.midnightcoder.cache.editors;

import dev.midnightcoder.cache.CacheManager;
import dev.midnightcoder.cache.model.NpcSpawnDefinition;
import javafx.geometry.Insets;
import javafx.scene.Node;
import javafx.scene.control.Label;
import javafx.scene.layout.VBox;

import java.util.function.IntFunction;

/**
 * Edits where an NPC spawns.
 *
 * @author Glabay | The Midnight Coder
 * @project MidnightRPG
 * @social Discord: Glabay
 * @website <a href="https://midnightcoder.dev">Midnight Coder</a>
 * @since 2026-12-11
 */
public class NpcSpawnEditor implements Editor {
    private final VBox root = new VBox(10);

    public NpcSpawnEditor(NpcSpawnDefinition def, CacheManager cacheManager) {
        root.setPadding(new Insets(10));
        IntFunction<String> regionName = id -> cacheManager.getRegions().stream()
            .filter(region -> region.getId() == id).findFirst().map(region -> region.getName()).orElse("(unknown region)");
        root.getChildren().addAll(
            new Label("Editing NPC Spawn ID: " + def.getId()),
            EditorFields.reference("Region ID", def.getRegionId(), regionName, def::setRegionId),
            EditorFields.reference("NPC ID", def.getNpcId(), EditorFields.npcName(cacheManager), def::setNpcId),
            EditorFields.integer("Tile X", def.getTileX(), def::setTileX),
            EditorFields.integer("Tile Y", def.getTileY(), def::setTileY),
            EditorFields.checkBox("Wanders", def.isWander(), def::setWander),
            new Label("Talk-to dialogue, for NPCs without special behaviour. Leave blank for none."),
            EditorFields.text("Dialogue ID", def.getDialogueId(), def::setDialogueId)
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
