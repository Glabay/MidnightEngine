package dev.midnightcoder.cache;

import dev.midnightcoder.cache.model.FireLogDefinition;
import dev.midnightcoder.cache.model.ItemDefinition;
import dev.midnightcoder.cache.model.NpcSpawnDefinition;
import dev.midnightcoder.cache.model.RegionDefinition;
import dev.midnightcoder.cache.model.ShopDefinition;
import dev.midnightcoder.cache.model.SkillRecipeDefinition;
import dev.midnightcoder.cache.model.NpcDropDefinition;
import dev.midnightcoder.cache.model.SkillResourceDefinition;
import dev.midnightcoder.cache.model.SpellDefinition;
import dev.midnightcoder.cache.model.WeaponDefinition;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.nio.file.Path;
import java.sql.SQLException;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Round-trip tests for the gameplay tables {@link DatabaseManager} adds to the cache.
 *
 * @author Glabay | The Midnight Coder
 * @project MidnightRPG
 * @social Discord: Glabay
 * @website <a href="https://midnightcoder.dev">Midnight Coder</a>
 * @since 2026-12-11
 */
@DisplayName("Gameplay table persistence")
class GameplayTablesTest {
    @TempDir
    Path tempDir;

    private DatabaseManager database;

    @BeforeEach
    void setUp() {
        database = new DatabaseManager("jdbc:sqlite:" + tempDir.resolve("cache.db"));
    }

    @Test
    @DisplayName("skill resources keep every field")
    void skillResourcesRoundTrip() throws SQLException {
        var tree = new SkillResourceDefinition(0);
        tree.setObjectId(14);
        tree.setSkill("WOODCUTTING");
        tree.setLevelRequired(15);
        tree.setExperience(37);
        tree.setProductItemId(21);
        tree.setDepletionChance(25);
        tree.setRespawnTicks(20);
        tree.setDepletedObjectId(6);
        database.saveSkillResources(List.of(tree));

        var loaded = database.loadSkillResources().getFirst();
        assertAll(
            () -> assertEquals(14, loaded.getObjectId()),
            () -> assertEquals("WOODCUTTING", loaded.getSkill()),
            () -> assertEquals(15, loaded.getLevelRequired()),
            () -> assertEquals(37, loaded.getExperience()),
            () -> assertEquals(21, loaded.getProductItemId()),
            () -> assertEquals(25, loaded.getDepletionChance()),
            () -> assertEquals(20, loaded.getRespawnTicks()),
            () -> assertEquals(6, loaded.getDepletedObjectId())
        );
    }

    @Test
    @DisplayName("saving replaces the previous rows instead of appending")
    void saveReplaces() throws SQLException {
        var bow = new WeaponDefinition(0);
        bow.setItemId(28);
        bow.setCombatType("RANGED");
        bow.setAttackRange(7);
        bow.setRequiresAmmo(true);
        database.saveWeapons(List.of(bow, new WeaponDefinition(1)));
        database.saveWeapons(List.of(bow));

        var weapons = database.loadWeapons();
        assertEquals(1, weapons.size());
        assertTrue(weapons.getFirst().isRequiresAmmo());
        assertEquals(7, weapons.getFirst().getAttackRange());
    }

    @Test
    @DisplayName("spells keep their rune costs")
    void spellsRoundTrip() throws SQLException {
        var spell = new SpellDefinition(0);
        spell.setName("Fire strike");
        spell.setRuneCosts("33:3,30:2");
        database.saveSpells(List.of(spell));

        var loaded = database.loadSpells().getFirst();
        assertEquals("Fire strike", loaded.getName());
        assertEquals(2, loaded.parseRuneCosts().size());
    }

    @Test
    @DisplayName("fire logs keep every field")
    void fireLogsRoundTrip() throws SQLException {
        var oak = new FireLogDefinition(0);
        oak.setItemId(21);
        oak.setLevelRequired(15);
        oak.setExperience(60);
        oak.setBurnTicks(120);
        oak.setFireObjectId(21);
        database.saveFireLogs(List.of(oak));

        var loaded = database.loadFireLogs().getFirst();
        assertAll(
            () -> assertEquals(21, loaded.getItemId()),
            () -> assertEquals(15, loaded.getLevelRequired()),
            () -> assertEquals(60, loaded.getExperience()),
            () -> assertEquals(120, loaded.getBurnTicks()),
            () -> assertEquals(21, loaded.getFireObjectId())
        );
    }

    @Test
    @DisplayName("NPC drops keep every field")
    void npcDropsRoundTrip() throws SQLException {
        var ore = new NpcDropDefinition(0);
        ore.setNpcId(2);
        ore.setItemId(14);
        ore.setRarity("COMMON");
        ore.setMinAmount(2);
        ore.setMaxAmount(4);
        ore.setWeight(10);
        database.saveNpcDrops(List.of(ore));

        var loaded = database.loadNpcDrops().getFirst();
        assertAll(
            () -> assertEquals(2, loaded.getNpcId()),
            () -> assertEquals(14, loaded.getItemId()),
            () -> assertEquals("COMMON", loaded.getRarity()),
            () -> assertEquals(2, loaded.getMinAmount()),
            () -> assertEquals(4, loaded.getMaxAmount()),
            () -> assertEquals(10, loaded.getWeight())
        );
    }

    @Test
    @DisplayName("recipes keep their amounts and tool")
    void recipeAmountsRoundTrip() throws SQLException {
        var arrows = new SkillRecipeDefinition(0);
        arrows.setSkill("FLETCHING");
        arrows.setInputItemId(49);
        arrows.setInputAmount(5);
        arrows.setSecondaryItemId(50);
        arrows.setSecondaryAmount(5);
        arrows.setOutputItemId(29);
        arrows.setOutputAmount(5);
        arrows.setToolItemId(39);
        database.saveSkillRecipes(List.of(arrows));

        var loaded = database.loadSkillRecipes().getFirst();
        assertAll(
            () -> assertEquals(5, loaded.getInputAmount()),
            () -> assertEquals(5, loaded.getSecondaryAmount()),
            () -> assertEquals(5, loaded.getOutputAmount()),
            () -> assertEquals(39, loaded.getToolItemId())
        );
    }

    @Test
    @DisplayName("items keep their wear requirement")
    void wearRequirementRoundTrip() throws SQLException {
        var platebody = new ItemDefinition(64);
        platebody.setName("Iron platebody");
        platebody.setRequiredSkill("DEFENCE");
        platebody.setRequiredLevel(10);
        database.saveItems(List.of(platebody, new ItemDefinition(65)));

        var loaded = database.loadItems();
        assertAll(
            () -> assertEquals("DEFENCE", loaded.getFirst().getRequiredSkill()),
            () -> assertEquals(10, loaded.getFirst().getRequiredLevel()),
            () -> assertEquals("", loaded.get(1).getRequiredSkill())
        );
    }

    @Test
    @DisplayName("regions keep their maps, grid place and arrival point")
    void regionsRoundTrip() throws SQLException {
        var island = new RegionDefinition(0);
        island.setName("Tutorial Island");
        island.setLandscapeMapId("land-uuid");
        island.setObjectMapId("objects-uuid");
        island.setGridX(-1);
        island.setGridY(4);
        island.setConnected(false);
        island.setSpawnX(37);
        island.setSpawnY(50);
        database.saveRegions(List.of(island));

        var loaded = database.loadRegions().getFirst();
        assertAll(
            () -> assertEquals("Tutorial Island", loaded.getName()),
            () -> assertEquals("land-uuid", loaded.getLandscapeMapId()),
            () -> assertEquals("objects-uuid", loaded.getObjectMapId()),
            () -> assertEquals(-1, loaded.getGridX()),
            () -> assertEquals(4, loaded.getGridY()),
            () -> assertFalse(loaded.isConnected()),
            () -> assertEquals(37, loaded.getSpawnX()),
            () -> assertEquals(50, loaded.getSpawnY())
        );
    }

    @Test
    @DisplayName("NPC spawns keep their place, wandering and dialogue")
    void npcSpawnsRoundTrip() throws SQLException {
        var guard = new NpcSpawnDefinition(3);
        guard.setRegionId(5);
        guard.setNpcId(12);
        guard.setTileX(40);
        guard.setTileY(41);
        guard.setWander(false);
        guard.setDialogueId("7");
        database.saveNpcSpawns(List.of(guard));

        var loaded = database.loadNpcSpawns().getFirst();
        assertAll(
            () -> assertEquals(3, loaded.getId()),
            () -> assertEquals(5, loaded.getRegionId()),
            () -> assertEquals(12, loaded.getNpcId()),
            () -> assertEquals(40, loaded.getTileX()),
            () -> assertEquals(41, loaded.getTileY()),
            () -> assertFalse(loaded.isWander()),
            () -> assertEquals("7", loaded.getDialogueId())
        );
    }

    @Test
    @DisplayName("shops keep their keeper, kind and stock")
    void shopsRoundTrip() throws SQLException {
        var store = new ShopDefinition(0);
        store.setName("General Store");
        store.setNpcId(10);
        store.setGeneralStore(true);
        store.setStock("17:5,54:2");
        database.saveShops(List.of(store));

        var loaded = database.loadShops().getFirst();
        assertAll(
            () -> assertEquals("General Store", loaded.getName()),
            () -> assertEquals(10, loaded.getNpcId()),
            () -> assertTrue(loaded.isGeneralStore()),
            () -> assertEquals(List.of(new ShopDefinition.StockEntry(17, 5), new ShopDefinition.StockEntry(54, 2)),
                loaded.parseStock())
        );
    }

    @Test
    @DisplayName("shop stock must be itemId:amount pairs, or empty for a shop that starts with nothing")
    void stockValidation() {
        assertAll(
            () -> assertTrue(ShopDefinition.isValidStock("1:5")),
            () -> assertTrue(ShopDefinition.isValidStock("1:5,2:10")),
            () -> assertTrue(ShopDefinition.isValidStock("")),
            () -> assertEquals(List.of(), new ShopDefinition(0).parseStock()),
            () -> assertFalse(ShopDefinition.isValidStock("1:5,")),
            () -> assertFalse(ShopDefinition.isValidStock("one:5"))
        );
    }
}
