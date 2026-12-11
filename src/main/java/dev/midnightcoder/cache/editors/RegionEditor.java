package dev.midnightcoder.cache.editors;

import dev.midnightcoder.cache.CacheManager;
import dev.midnightcoder.cache.model.RegionDefinition;
import javafx.geometry.Insets;
import javafx.scene.Node;
import javafx.scene.control.Label;
import javafx.scene.layout.VBox;

import java.util.UUID;
import java.util.function.Predicate;

/**
 * Edits a region of the world.
 *
 * @author Glabay | The Midnight Coder
 * @project MidnightRPG
 * @social Discord: Glabay
 * @website <a href="https://midnightcoder.dev">Midnight Coder</a>
 * @since 2026-12-11
 */
public class RegionEditor implements Editor {
    private final VBox root = new VBox(10);

    public RegionEditor(RegionDefinition def, CacheManager cacheManager) {
        root.setPadding(new Insets(10));
        Predicate<String> isCachedMap = value -> isCachedMap(cacheManager, value);
        root.getChildren().addAll(
            new Label("Editing Region ID: " + def.getId()),
            new Label("Connected regions sit on a grid: walking off the east edge of (x, y) leads into (x + 1, y)."
                + " Every region must be the same size as its neighbours."),
            EditorFields.text("Name", def.getName(), def::setName),
            EditorFields.validatedText("Ground map ID", def.getLandscapeMapId(), isCachedMap, def::setLandscapeMapId),
            EditorFields.validatedText("Object map ID", def.getObjectMapId(), isCachedMap, def::setObjectMapId),
            EditorFields.integer("Grid X", def.getGridX(), def::setGridX),
            EditorFields.integer("Grid Y", def.getGridY(), def::setGridY),
            EditorFields.checkBox("Connected to neighbours", def.isConnected(), def::setConnected),
            EditorFields.integer("Arrival tile X", def.getSpawnX(), def::setSpawnX),
            EditorFields.integer("Arrival tile Y", def.getSpawnY(), def::setSpawnY)
        );
    }

    private static boolean isCachedMap(CacheManager cacheManager, String value) {
        try {
            var id = UUID.fromString(value.strip());
            return cacheManager.getMaps().stream().anyMatch(map -> map.getId().equals(id));
        }
        catch (IllegalArgumentException e) {
            return false;
        }
    }

    @Override
    public Node getView() {
        return root;
    }

    @Override
    public void save() {
    }
}
