package dev.midnightcoder.cache.editors;

import dev.midnightcoder.cache.CacheManager;
import javafx.scene.control.CheckBox;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;

import java.util.List;
import java.util.function.Consumer;
import java.util.function.IntConsumer;
import java.util.function.IntFunction;
import java.util.function.Predicate;

/**
 * Shared form controls for the skill and combat definition editors.
 *
 * @author Glabay | The Midnight Coder
 * @project MidnightRPG
 * @social Discord: Glabay
 * @website <a href="https://midnightcoder.dev">Midnight Coder</a>
 * @since 2026-12-11
 */
final class EditorFields {
    /** Mirrors the game's SkillType names; the game rejects unknown values when it loads the cache. */
    static final List<String> SKILLS = List.of(
        "ATTACK", "STRENGTH", "DEFENCE", "RANGED", "MAGIC", "HITPOINTS",
        "MINING", "BLACKSMITH", "WOODCUTTING", "FISHING", "COOKING", "FIREMAKING", "FLETCHING", "CRAFTING"
    );
    /** Shown in skill pickers where no skill is a valid answer; stored as an empty string. */
    static final String NO_SKILL = "NONE";
    static final List<String> COMBAT_TYPES = List.of("MELEE", "RANGED", "MAGIC");
    static final List<String> DROP_RARITIES = List.of("ALWAYS", "COMMON", "UNCOMMON", "RARE", "ULTRA");

    private static final String INVALID_STYLE = "-fx-border-color: #d9534f; -fx-border-width: 2;";

    private EditorFields() {
    }

    static HBox text(String label, String initial, Consumer<String> consumer) {
        return validatedText(label, initial, _ -> true, consumer);
    }

    /**
     * Only passes values the validator accepts to the consumer, and flags rejected input so it is never lost silently.
     */
    static HBox validatedText(String label, String initial, Predicate<String> validator, Consumer<String> consumer) {
        var field = new TextField(initial);
        field.textProperty().addListener((_, _, newVal) -> {
            var valid = validator.test(newVal);
            field.setStyle(valid ? "" : INVALID_STYLE);
            if (valid) {
                consumer.accept(newVal);
            }
        });
        HBox.setHgrow(field, Priority.ALWAYS);
        return new HBox(5, new Label(label + ":"), field);
    }

    static HBox integer(String label, int initial, IntConsumer consumer) {
        return validatedText(label, String.valueOf(initial), EditorFields::isInteger,
            value -> consumer.accept(Integer.parseInt(value.strip())));
    }

    /**
     * An id field that shows what the id currently points at, so editors do not have to memorise cache ids.
     */
    static HBox reference(String label, int initial, IntFunction<String> nameLookup, IntConsumer consumer) {
        var resolved = new Label(nameLookup.apply(initial));
        var box = integer(label, initial, value -> {
            consumer.accept(value);
            resolved.setText(nameLookup.apply(value));
        });
        box.getChildren().add(resolved);
        return box;
    }

    static CheckBox checkBox(String label, boolean initial, Consumer<Boolean> consumer) {
        var box = new CheckBox(label);
        box.setSelected(initial);
        box.selectedProperty().addListener((_, _, newVal) -> consumer.accept(newVal));
        return box;
    }

    static HBox choice(String label, List<String> choices, String initial, Consumer<String> consumer) {
        var comboBox = new ComboBox<String>();
        comboBox.getItems().addAll(choices);
        comboBox.setValue(initial);
        comboBox.valueProperty().addListener((_, _, newVal) -> {
            if (newVal != null) {
                consumer.accept(newVal);
            }
        });
        return new HBox(5, new Label(label + ":"), comboBox);
    }

    static IntFunction<String> itemName(CacheManager cacheManager) {
        return id -> id < 0 ? "(none)" : cacheManager.getItems().stream()
            .filter(def -> def.getId() == id)
            .findFirst()
            .map(def -> def.getName())
            .orElse("(unknown item)");
    }

    static IntFunction<String> npcName(CacheManager cacheManager) {
        return id -> id < 0 ? "(none)" : cacheManager.getNpcs().stream()
            .filter(def -> def.getId() == id)
            .findFirst()
            .map(def -> def.getName())
            .orElse("(unknown NPC)");
    }

    static IntFunction<String> objectName(CacheManager cacheManager) {
        return id -> id < 0 ? "(none)" : cacheManager.getObjects().stream()
            .filter(def -> def.getId() == id)
            .findFirst()
            .map(def -> def.getName())
            .orElse("(unknown object)");
    }

    static IntFunction<String> textureName(CacheManager cacheManager) {
        return id -> id < 0 ? "(none)" : cacheManager.getTextures().stream()
            .anyMatch(def -> def.getId() == id) ? "texture " + id : "(unknown texture)";
    }

    private static boolean isInteger(String value) {
        try {
            Integer.parseInt(value.strip());
            return true;
        }
        catch (NumberFormatException _) {
            return false;
        }
    }
}
