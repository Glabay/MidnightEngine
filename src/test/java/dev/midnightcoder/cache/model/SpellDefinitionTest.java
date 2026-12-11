package dev.midnightcoder.cache.model;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Unit tests for the rune cost format stored on {@link SpellDefinition}.
 *
 * @author Glabay | The Midnight Coder
 * @project MidnightRPG
 * @social Discord: Glabay
 * @website <a href="https://midnightcoder.dev">Midnight Coder</a>
 * @since 2026-12-11
 */
@DisplayName("SpellDefinition Tests")
class SpellDefinitionTest {

    @Test
    @DisplayName("parses each rune and amount in order")
    void parsesRuneCosts() {
        var spell = new SpellDefinition(0);
        spell.setRuneCosts("33:3,30:2");
        assertEquals(
            List.of(new SpellDefinition.RuneCost(33, 3), new SpellDefinition.RuneCost(30, 2)),
            spell.parseRuneCosts()
        );
    }

    @Test
    @DisplayName("a blank cost means the spell is free")
    void blankIsFree() {
        var spell = new SpellDefinition(0);
        spell.setRuneCosts("");
        assertTrue(spell.parseRuneCosts().isEmpty());
    }

    @ParameterizedTest
    @ValueSource(strings = {"30", "30:", ":1", "30:0", "30:1,", "30:1;31:1", "a:1"})
    @DisplayName("rejects malformed rune costs")
    void rejectsMalformed(String runeCosts) {
        assertFalse(SpellDefinition.isValidRuneCosts(runeCosts));
        var spell = new SpellDefinition(7);
        spell.setRuneCosts(runeCosts);
        assertThrows(IllegalStateException.class, spell::parseRuneCosts);
    }
}
