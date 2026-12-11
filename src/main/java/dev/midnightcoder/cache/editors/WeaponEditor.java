package dev.midnightcoder.cache.editors;

import dev.midnightcoder.cache.CacheManager;
import dev.midnightcoder.cache.model.WeaponDefinition;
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
public class WeaponEditor implements Editor {
    private final VBox root = new VBox(10);

    public WeaponEditor(WeaponDefinition def, CacheManager cacheManager) {
        root.setPadding(new Insets(10));
        root.getChildren().addAll(
            new Label("Editing Weapon ID: " + def.getId()),
            new Label("Combat behaviour of an equippable item. Bonuses and attack speed live on the item itself."),
            EditorFields.reference("Item ID", def.getItemId(), EditorFields.itemName(cacheManager), def::setItemId),
            EditorFields.choice("Combat type", EditorFields.COMBAT_TYPES, def.getCombatType(), def::setCombatType),
            EditorFields.integer("Attack range (tiles)", def.getAttackRange(), def::setAttackRange),
            EditorFields.checkBox("Requires ammunition in the quiver", def.isRequiresAmmo(), def::setRequiresAmmo)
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
