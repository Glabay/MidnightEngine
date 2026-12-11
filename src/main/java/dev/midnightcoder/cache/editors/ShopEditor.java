package dev.midnightcoder.cache.editors;

import dev.midnightcoder.cache.CacheManager;
import dev.midnightcoder.cache.model.ShopDefinition;
import javafx.geometry.Insets;
import javafx.scene.Node;
import javafx.scene.control.Label;
import javafx.scene.layout.VBox;

/**
 * Edits a shop and its stock.
 *
 * @author Glabay | The Midnight Coder
 * @project MidnightRPG
 * @social Discord: Glabay
 * @website <a href="https://midnightcoder.dev">Midnight Coder</a>
 * @since 2026-12-11
 */
public class ShopEditor implements Editor {
    private final VBox root = new VBox(10);

    public ShopEditor(ShopDefinition def, CacheManager cacheManager) {
        root.setPadding(new Insets(10));
        root.getChildren().addAll(
            new Label("Editing Shop ID: " + def.getId()),
            new Label("Shops sell at an item's value and buy at 40% of it. Stock slowly returns to these amounts."),
            EditorFields.text("Name", def.getName(), def::setName),
            EditorFields.reference("Shopkeeper NPC ID", def.getNpcId(), EditorFields.npcName(cacheManager), def::setNpcId),
            EditorFields.checkBox("General store (buys any tradeable item)", def.isGeneralStore(), def::setGeneralStore),
            EditorFields.validatedText("Stock (itemId:amount,itemId:amount)", def.getStock(), ShopDefinition::isValidStock, def::setStock)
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
