package dev.midnightcoder.cache;

import dev.midnightcoder.cache.model.*;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.File;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.UUID;

public class DatabaseManager {
    private static final Logger log = LoggerFactory.getLogger(DatabaseManager.class);
    private static final String DB_URL = "jdbc:sqlite:midnight_cache/cache.db";
    private final String dbUrl;

    public DatabaseManager() {
        this(DB_URL);
    }

    public DatabaseManager(String dbUrl) {
        this.dbUrl = dbUrl;
        try {
            Class.forName("org.sqlite.JDBC");
            if (dbUrl.startsWith("jdbc:sqlite:") && !dbUrl.equals("jdbc:sqlite::memory:")) {
                var filePath = dbUrl.substring("jdbc:sqlite:".length());
                var dbFile = new File(filePath);
                if (dbFile.getParentFile() != null && !dbFile.getParentFile().exists()) {
                    dbFile.getParentFile().mkdirs();
                }
            }
            init();
            initGameplayTables();
        }
        catch (ClassNotFoundException | SQLException e) {
            log.error("Failed to initialize database: {}", e.getMessage());
        }
    }

    private Connection getConnection() throws SQLException {
        return DriverManager.getConnection(dbUrl);
    }

    private void init() throws SQLException {
        try (var conn = getConnection(); var stmt = conn.createStatement()) {
            stmt.execute("CREATE TABLE IF NOT EXISTS sprites (" +
                "id INTEGER PRIMARY KEY," +
                "png_data BLOB," +
                "width INTEGER," +
                "height INTEGER)");

            stmt.execute("CREATE TABLE IF NOT EXISTS sprite_sheets (" +
                "id INTEGER PRIMARY KEY," +
                "sprite_id INTEGER," +
                "rows INTEGER," +
                "cols INTEGER," +
                "frame_width INTEGER," +
                "frame_height INTEGER)");

            stmt.execute("CREATE TABLE IF NOT EXISTS textures (" +
                "id INTEGER PRIMARY KEY," +
                "sprite_id INTEGER," +
                "sprite_sheet_id INTEGER," +
                "frame_index INTEGER," +
                "color_hex TEXT)");

            stmt.execute("CREATE TABLE IF NOT EXISTS items (" +
                "id INTEGER PRIMARY KEY," +
                "name TEXT," +
                "description TEXT," +
                "sprite_id INTEGER," +
                "off_accuracy INTEGER," +
                "off_melee INTEGER," +
                "off_ranged INTEGER," +
                "off_magic INTEGER," +
                "def_melee INTEGER," +
                "def_ranged INTEGER," +
                "def_magic INTEGER," +
                "atk_speed INTEGER," +
                "value INTEGER," +
                "tradeable INTEGER," +
                "equippable INTEGER," +
                "equip_slot INTEGER," +
                "backpack_actions TEXT," +
                "ground_actions TEXT)");

            // Migrations
            try { stmt.execute("ALTER TABLE items ADD COLUMN equippable INTEGER DEFAULT 0"); } catch (SQLException ignored) {}
            try { stmt.execute("ALTER TABLE items ADD COLUMN equip_slot INTEGER DEFAULT 0"); } catch (SQLException ignored) {}

            stmt.execute("CREATE TABLE IF NOT EXISTS npcs (" +
                "id INTEGER PRIMARY KEY," +
                "name TEXT," +
                "description TEXT," +
                "sprite_sheet_id INTEGER," +
                "size INTEGER," +
                "combat_level INTEGER," +
                "actions TEXT," +
                "atk_speed INTEGER," +
                "health INTEGER," +
                "attack INTEGER," +
                "strength INTEGER," +
                "defence INTEGER," +
                "ranged INTEGER," +
                "magic INTEGER)");

            // Migrations for npcs
            try { stmt.execute("ALTER TABLE npcs ADD COLUMN atk_speed INTEGER DEFAULT 4"); } catch (SQLException ignored) {}
            try { stmt.execute("ALTER TABLE npcs ADD COLUMN health INTEGER DEFAULT 10"); } catch (SQLException ignored) {}
            try { stmt.execute("ALTER TABLE npcs ADD COLUMN attack INTEGER DEFAULT 1"); } catch (SQLException ignored) {}
            try { stmt.execute("ALTER TABLE npcs ADD COLUMN strength INTEGER DEFAULT 1"); } catch (SQLException ignored) {}
            try { stmt.execute("ALTER TABLE npcs ADD COLUMN defence INTEGER DEFAULT 1"); } catch (SQLException ignored) {}
            try { stmt.execute("ALTER TABLE npcs ADD COLUMN ranged INTEGER DEFAULT 1"); } catch (SQLException ignored) {}
            try { stmt.execute("ALTER TABLE npcs ADD COLUMN magic INTEGER DEFAULT 1"); } catch (SQLException ignored) {}
            try { stmt.execute("ALTER TABLE npcs ADD COLUMN death_delay INTEGER DEFAULT 4"); } catch (SQLException ignored) {}

            stmt.execute("CREATE TABLE IF NOT EXISTS objects (" +
                "id INTEGER PRIMARY KEY," +
                "name TEXT," +
                "description TEXT," +
                "texture_id INTEGER," +
                "actions TEXT)");

            stmt.execute("CREATE TABLE IF NOT EXISTS maps (" +
                "id TEXT PRIMARY KEY," +
                "file_name TEXT," +
                "png_data BLOB)");

            stmt.execute("CREATE TABLE IF NOT EXISTS audio (" +
                "id INTEGER PRIMARY KEY," +
                "name TEXT," +
                "data BLOB," +
                "compressed_size INTEGER," +
                "duration REAL)");

            stmt.execute("CREATE TABLE IF NOT EXISTS dialogues (" +
                "id INTEGER PRIMARY KEY," +
                "dialogue_id TEXT," +
                "start_frame_id TEXT," +
                "frames BLOB)");
        }
    }

    // Sprites
    public List<Sprite> loadSprites() throws SQLException {
        var list = new ArrayList<Sprite>();
        try (var conn = getConnection();
             var stmt = conn.createStatement();
             var rs = stmt.executeQuery("SELECT * FROM sprites ORDER BY id")) {
            while (rs.next()) {
                list.add(new Sprite(
                    rs.getInt("id"),
                    rs.getBytes("png_data"),
                    rs.getInt("width"),
                    rs.getInt("height")
                ));
            }
        }
        return list;
    }

    public void saveSprites(List<Sprite> sprites) throws SQLException {
        try (var conn = getConnection()) {
            conn.setAutoCommit(false);
            try (var pstmt = conn.prepareStatement("INSERT OR REPLACE INTO sprites (id, png_data, width, height) VALUES (?, ?, ?, ?)")) {
                for (Sprite s : sprites) {
                    pstmt.setInt(1, s.getId());
                    pstmt.setBytes(2, s.getPngData());
                    pstmt.setInt(3, s.getWidth());
                    pstmt.setInt(4, s.getHeight());
                    pstmt.addBatch();
                }
                pstmt.executeBatch();
                conn.commit();
            }
            catch (SQLException e) {
                conn.rollback();
                throw e;
            }
        }
    }

    // SpriteSheets
    public List<SpriteSheet> loadSpriteSheets() throws SQLException {
        var list = new ArrayList<SpriteSheet>();
        try (var conn = getConnection();
             var stmt = conn.createStatement();
             var rs = stmt.executeQuery("SELECT * FROM sprite_sheets ORDER BY id")) {
            while (rs.next()) {
                list.add(new SpriteSheet(
                    rs.getInt("id"),
                    rs.getInt("sprite_id"),
                    rs.getInt("rows"),
                    rs.getInt("cols"),
                    rs.getInt("frame_width"),
                    rs.getInt("frame_height")
                ));
            }
        }
        return list;
    }

    public void saveSpriteSheets(List<SpriteSheet> sheets) throws SQLException {
        try (var conn = getConnection()) {
            conn.setAutoCommit(false);
            try (var pstmt = conn.prepareStatement("INSERT OR REPLACE INTO sprite_sheets (id, sprite_id, rows, cols, frame_width, frame_height) VALUES (?, ?, ?, ?, ?, ?)")) {
                for (SpriteSheet s : sheets) {
                    pstmt.setInt(1, s.getId());
                    pstmt.setInt(2, s.getSpriteId());
                    pstmt.setInt(3, s.getRows());
                    pstmt.setInt(4, s.getCols());
                    pstmt.setInt(5, s.getFrameWidth());
                    pstmt.setInt(6, s.getFrameHeight());
                    pstmt.addBatch();
                }
                pstmt.executeBatch();
                conn.commit();
            }
            catch (SQLException e) {
                conn.rollback();
                throw e;
            }
        }
    }

    // Textures
    public List<Texture> loadTextures() throws SQLException {
        var list = new ArrayList<Texture>();
        try (var conn = getConnection();
             var stmt = conn.createStatement();
             var rs = stmt.executeQuery("SELECT * FROM textures ORDER BY id")) {
            while (rs.next()) {
                var t = new Texture(rs.getInt("id"), rs.getInt("sprite_id"), rs.getString("color_hex"));
                    t.setSpriteSheetId(rs.getInt("sprite_sheet_id"));
                    t.setFrameIndex(rs.getInt("frame_index"));
                list.add(t);
            }
        }
        return list;
    }

    public void saveTextures(List<Texture> textures) throws SQLException {
        try (var conn = getConnection()) {
            conn.setAutoCommit(false);
            try (var pstmt = conn.prepareStatement("INSERT OR REPLACE INTO textures (id, sprite_id, sprite_sheet_id, frame_index, color_hex) VALUES (?, ?, ?, ?, ?)")) {
                for (Texture t : textures) {
                    pstmt.setInt(1, t.getId());
                    pstmt.setInt(2, t.getSpriteId());
                    pstmt.setInt(3, t.getSpriteSheetId());
                    pstmt.setInt(4, t.getFrameIndex());
                    pstmt.setString(5, t.getColorHex());
                    pstmt.addBatch();
                }
                pstmt.executeBatch();
                conn.commit();
            }
            catch (SQLException e) {
                conn.rollback();
                throw e;
            }
        }
    }

    // Items
    public List<ItemDefinition> loadItems() throws SQLException {
        var list = new ArrayList<ItemDefinition>();
        try (var conn = getConnection();
             var stmt = conn.createStatement();
             var rs = stmt.executeQuery("SELECT * FROM items ORDER BY id")) {
            while (rs.next()) {
                var def = new ItemDefinition(rs.getInt("id"));
                    def.setName(rs.getString("name"));
                    def.setDescription(rs.getString("description"));
                    def.setSpriteId(rs.getInt("sprite_id"));
                    def.setOffAccuracy(rs.getInt("off_accuracy"));
                    def.setOffMelee(rs.getInt("off_melee"));
                    def.setOffRanged(rs.getInt("off_ranged"));
                    def.setOffMagic(rs.getInt("off_magic"));
                    def.setDefMelee(rs.getInt("def_melee"));
                    def.setDefRanged(rs.getInt("def_ranged"));
                    def.setDefMagic(rs.getInt("def_magic"));
                    def.setAtkSpeed(rs.getInt("atk_speed"));
                    def.setValue(rs.getInt("value"));
                    def.setTradeable(rs.getInt("tradeable") == 1);
                    def.setEquippable(rs.getInt("equippable") == 1);
                    def.setEquipSlot(rs.getInt("equip_slot"));
                    def.setStackable(rs.getInt("stackable") == 1);
                    def.setHealAmount(rs.getInt("heal_amount"));
                    def.setRequiredSkill(Objects.requireNonNullElse(rs.getString("req_skill"), ""));
                    def.setRequiredLevel(rs.getInt("req_level"));

                String bpActionsStr = rs.getString("backpack_actions");
                if (bpActionsStr != null) {
                    String[] bpActions = bpActionsStr.split("\\|", -1);
                    System.arraycopy(bpActions, 0, def.getBackpackActions(), 0, Math.min(bpActions.length, 5));
                }

                String grActionsStr = rs.getString("ground_actions");
                if (grActionsStr != null) {
                    String[] grActions = grActionsStr.split("\\|", -1);
                    System.arraycopy(grActions, 0, def.getGroundActions(), 0, Math.min(grActions.length, 5));
                }

                list.add(def);
            }
        }
        return list;
    }

    public void saveItems(List<ItemDefinition> items) throws SQLException {
        try (var conn = getConnection()) {
            conn.setAutoCommit(false);
            try (var pstmt = conn.prepareStatement("INSERT OR REPLACE INTO items (id, name, description, sprite_id, off_accuracy, off_melee, off_ranged, off_magic, def_melee, def_ranged, def_magic, atk_speed, value, tradeable, equippable, equip_slot, backpack_actions, ground_actions, stackable, heal_amount, req_skill, req_level) VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)")) {
                for (ItemDefinition def : items) {
                    pstmt.setInt(1, def.getId());
                    pstmt.setString(2, def.getName());
                    pstmt.setString(3, def.getDescription());
                    pstmt.setInt(4, def.getSpriteId());
                    pstmt.setInt(5, def.getOffAccuracy());
                    pstmt.setInt(6, def.getOffMelee());
                    pstmt.setInt(7, def.getOffRanged());
                    pstmt.setInt(8, def.getOffMagic());
                    pstmt.setInt(9, def.getDefMelee());
                    pstmt.setInt(10, def.getDefRanged());
                    pstmt.setInt(11, def.getDefMagic());
                    pstmt.setInt(12, def.getAtkSpeed());
                    pstmt.setInt(13, def.getValue());
                    pstmt.setInt(14, def.isTradeable() ? 1 : 0);
                    pstmt.setInt(15, def.isEquippable() ? 1 : 0);
                    pstmt.setInt(16, def.getEquipSlot());
                    pstmt.setString(17, String.join("|", def.getBackpackActions()));
                    pstmt.setString(18, String.join("|", def.getGroundActions()));
                    pstmt.setInt(19, def.isStackable() ? 1 : 0);
                    pstmt.setInt(20, def.getHealAmount());
                    pstmt.setString(21, def.getRequiredSkill());
                    pstmt.setInt(22, def.getRequiredLevel());
                    pstmt.addBatch();
                }
                pstmt.executeBatch();
                conn.commit();
            }
            catch (SQLException e) {
                conn.rollback();
                throw e;
            }
        }
    }

    // NPCs
    public List<NPCDefinition> loadNpcs() throws SQLException {
        var list = new ArrayList<NPCDefinition>();
        try (var conn = getConnection();
             var stmt = conn.createStatement();
             var rs = stmt.executeQuery("SELECT * FROM npcs ORDER BY id")) {
            while (rs.next()) {
                var def = new NPCDefinition(rs.getInt("id"));
                def.setName(rs.getString("name"));
                def.setDescription(rs.getString("description"));
                def.setSpriteSheetId(rs.getInt("sprite_sheet_id"));
                def.setSize(rs.getInt("size"));
                def.setCombatLevel(rs.getInt("combat_level"));

                String[] actions = rs.getString("actions").split("\\|", -1);
                System.arraycopy(actions, 0, def.getActions(), 0, Math.min(actions.length, 5));

                int atkSpeed = rs.getInt("atk_speed");
                def.setAttackSpeed(atkSpeed > 0 ? atkSpeed : 4);

                int health = rs.getInt("health");
                def.setHealth(health > 0 ? health : (def.getCombatLevel() > 0 ? def.getCombatLevel() * 2 : 10));

                int attack = rs.getInt("attack");
                def.setAttack(attack > 0 ? attack : 1);

                int strength = rs.getInt("strength");
                def.setStrength(strength > 0 ? strength : 1);

                int defence = rs.getInt("defence");
                def.setDefence(defence > 0 ? defence : 1);

                int ranged = rs.getInt("ranged");
                def.setRanged(ranged > 0 ? ranged : 1);

                int magic = rs.getInt("magic");
                def.setMagic(magic > 0 ? magic : 1);

                int deathDelay = 4;
                try {
                    deathDelay = rs.getInt("death_delay");
                } catch (SQLException ignored) {}
                def.setDeathDelay(deathDelay > 0 ? deathDelay : 4);
                def.setRespawnTicks(rs.getInt("respawn_ticks"));

                list.add(def);
            }
        }
        return list;
    }

    public void saveNpcs(List<NPCDefinition> npcs) throws SQLException {
        try (var conn = getConnection()) {
            conn.setAutoCommit(false);
            try (var pstmt = conn.prepareStatement("INSERT OR REPLACE INTO npcs (id, name, description, sprite_sheet_id, size, combat_level, actions, atk_speed, health, attack, strength, defence, ranged, magic, death_delay, respawn_ticks) VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)")) {
                for (NPCDefinition def : npcs) {
                    pstmt.setInt(1, def.getId());
                    pstmt.setString(2, def.getName());
                    pstmt.setString(3, def.getDescription());
                    pstmt.setInt(4, def.getSpriteSheetId());
                    pstmt.setInt(5, def.getSize());
                    pstmt.setInt(6, def.getCombatLevel());
                    pstmt.setString(7, String.join("|", def.getActions()));
                    pstmt.setInt(8, def.getAttackSpeed());
                    pstmt.setInt(9, def.getHealth());
                    pstmt.setInt(10, def.getAttack());
                    pstmt.setInt(11, def.getStrength());
                    pstmt.setInt(12, def.getDefence());
                    pstmt.setInt(13, def.getRanged());
                    pstmt.setInt(14, def.getMagic());
                    pstmt.setInt(15, def.getDeathDelay() > 0 ? def.getDeathDelay() : 4);
                    pstmt.setInt(16, def.getRespawnTicks());
                    pstmt.addBatch();
                }
                pstmt.executeBatch();
                conn.commit();
            }
            catch (SQLException e) {
                conn.rollback();
                throw e;
            }
        }
    }

    // Objects
    public List<ObjectDefinition> loadObjects() throws SQLException {
        var list = new ArrayList<ObjectDefinition>();
        try (var conn = getConnection();
             var stmt = conn.createStatement();
             var rs = stmt.executeQuery("SELECT * FROM objects ORDER BY id")) {
            while (rs.next()) {
                var def = new ObjectDefinition(rs.getInt("id"));
                    def.setName(rs.getString("name"));
                    def.setDescription(rs.getString("description"));
                    def.setTextureId(rs.getInt("texture_id"));
                    def.setSize(Math.max(1, rs.getInt("size")));

                String[] actions = rs.getString("actions").split("\\|", -1);
                System.arraycopy(actions, 0, def.getActions(), 0, Math.min(actions.length, 5));

                list.add(def);
            }
        }
        return list;
    }

    public void saveObjects(List<ObjectDefinition> objects) throws SQLException {
        try (var conn = getConnection()) {
            conn.setAutoCommit(false);
            try (var pstmt = conn.prepareStatement("INSERT OR REPLACE INTO objects (id, name, description, texture_id, actions, size) VALUES (?, ?, ?, ?, ?, ?)")) {
                for (ObjectDefinition def : objects) {
                    pstmt.setInt(1, def.getId());
                    pstmt.setString(2, def.getName());
                    pstmt.setString(3, def.getDescription());
                    pstmt.setInt(4, def.getTextureId());
                    pstmt.setString(5, String.join("|", def.getActions()));
                    pstmt.setInt(6, def.getSize());
                    pstmt.addBatch();
                }
                pstmt.executeBatch();
                conn.commit();
            }
            catch (SQLException e) {
                conn.rollback();
                throw e;
            }
        }
    }

    // Maps
    public List<MapDefinition> loadMaps() throws SQLException {
        var list = new ArrayList<MapDefinition>();
        try (var conn = getConnection();
             var stmt = conn.createStatement();
             var rs = stmt.executeQuery("SELECT * FROM maps")) {
            while (rs.next()) {
                var def = new MapDefinition(UUID.fromString(rs.getString("id")), rs.getBytes("png_data"));
                    def.setFileName(rs.getString("file_name"));
                list.add(def);
            }
        }
        return list;
    }

    public void saveMaps(List<MapDefinition> maps) throws SQLException {
        try (var conn = getConnection()) {
            conn.setAutoCommit(false);
            try (var pstmt = conn.prepareStatement("INSERT OR REPLACE INTO maps (id, file_name, png_data) VALUES (?, ?, ?)")) {
                for (MapDefinition def : maps) {
                    pstmt.setString(1, def.getId().toString());
                    pstmt.setString(2, def.getFileName());
                    pstmt.setBytes(3, def.getPngData());
                    pstmt.addBatch();
                }
                pstmt.executeBatch();
                conn.commit();
            }
            catch (SQLException e) {
                conn.rollback();
                throw e;
            }
        }
    }

    // Audio
    public List<AudioDefinition> loadAudio() throws SQLException {
        var list = new ArrayList<AudioDefinition>();
        try (var conn = getConnection();
             var stmt = conn.createStatement();
             var rs = stmt.executeQuery("SELECT * FROM audio ORDER BY id")) {
            while (rs.next()) {
                list.add(new AudioDefinition(
                    rs.getInt("id"),
                    rs.getString("name"),
                    rs.getBytes("data"),
                    rs.getLong("compressed_size"),
                    rs.getDouble("duration")
                ));
            }
        }
        return list;
    }

    public void saveAudio(List<AudioDefinition> audio) throws SQLException {
        try (var conn = getConnection()) {
            conn.setAutoCommit(false);
            try (var pstmt = conn.prepareStatement("INSERT OR REPLACE INTO audio (id, name, data, compressed_size, duration) VALUES (?, ?, ?, ?, ?)")) {
                for (var def : audio) {
                    pstmt.setInt(1, def.getId());
                    pstmt.setString(2, def.getName());
                    pstmt.setBytes(3, def.getData());
                    pstmt.setLong(4, def.getCompressedSize());
                    pstmt.setDouble(5, def.getDuration());
                    pstmt.addBatch();
                }
                pstmt.executeBatch();
                conn.commit();
            }
            catch (SQLException e) {
                conn.rollback();
                throw e;
            }
        }
    }

    // Dialogues
    @SuppressWarnings("unchecked")
    public List<DialogueDefinition> loadDialogues() throws SQLException {
        var list = new ArrayList<DialogueDefinition>();
        try (var conn = getConnection();
             var stmt = conn.createStatement();
             var rs = stmt.executeQuery("SELECT * FROM dialogues ORDER BY id")) {
            while (rs.next()) {
                var def = new DialogueDefinition(rs.getInt("id"));
                def.setDialogueId(rs.getString("dialogue_id"));
                def.setStartFrameId(rs.getString("start_frame_id"));

                byte[] framesData = rs.getBytes("frames");
                if (framesData != null) {
                    try (var bais = new java.io.ByteArrayInputStream(framesData);
                         var ois = new java.io.ObjectInputStream(bais)) {
                        def.setFrames((List<DialogueFrameDefinition>) ois.readObject());
                    } catch (Exception e) {
                        log.error("Error deserializing dialogue frames for ID {}: {}", def.getId(), e.getMessage());
                    }
                }
                list.add(def);
            }
        }
        return list;
    }

    public void saveDialogues(List<DialogueDefinition> dialogues) throws SQLException {
        try (var conn = getConnection()) {
            conn.setAutoCommit(false);
            try (var pstmt = conn.prepareStatement("INSERT OR REPLACE INTO dialogues (id, dialogue_id, start_frame_id, frames) VALUES (?, ?, ?, ?)")) {
                for (DialogueDefinition def : dialogues) {
                    pstmt.setInt(1, def.getId());
                    pstmt.setString(2, def.getDialogueId());
                    pstmt.setString(3, def.getStartFrameId());

                    try (var baos = new java.io.ByteArrayOutputStream();
                         var oos = new java.io.ObjectOutputStream(baos)) {
                        oos.writeObject(def.getFrames());
                        pstmt.setBytes(4, baos.toByteArray());
                    } catch (java.io.IOException e) {
                        log.error("Error serializing dialogue frames for ID {}: {}", def.getId(), e.getMessage());
                        pstmt.setNull(4, java.sql.Types.BLOB);
                    }
                    pstmt.addBatch();
                }
                pstmt.executeBatch();
                conn.commit();
            }
            catch (SQLException e) {
                conn.rollback();
                throw e;
            }
        }
    }

    // Skill and combat definitions

    @FunctionalInterface
    private interface RowMapper<T> {
        T map(ResultSet rs) throws SQLException;
    }

    @FunctionalInterface
    private interface RowBinder<T> {
        void bind(PreparedStatement ps, T row) throws SQLException;
    }

    private void initGameplayTables() throws SQLException {
        try (var conn = getConnection(); var stmt = conn.createStatement()) {
            stmt.execute("CREATE TABLE IF NOT EXISTS skill_resources (id INTEGER PRIMARY KEY, object_id INTEGER, skill TEXT," +
                " level_required INTEGER, experience INTEGER, product_item_id INTEGER, depletion_chance INTEGER," +
                " respawn_ticks INTEGER, depleted_object_id INTEGER)");
            stmt.execute("CREATE TABLE IF NOT EXISTS skill_tools (id INTEGER PRIMARY KEY, item_id INTEGER, skill TEXT," +
                " power INTEGER, level_required INTEGER)");
            stmt.execute("CREATE TABLE IF NOT EXISTS skill_recipes (id INTEGER PRIMARY KEY, skill TEXT, station_object_id INTEGER," +
                " input_item_id INTEGER, secondary_item_id INTEGER, output_item_id INTEGER, fail_item_id INTEGER," +
                " level_required INTEGER, experience INTEGER, no_fail_level INTEGER)");
            stmt.execute("CREATE TABLE IF NOT EXISTS weapons (id INTEGER PRIMARY KEY, item_id INTEGER, combat_type TEXT," +
                " attack_range INTEGER, requires_ammo INTEGER)");
            stmt.execute("CREATE TABLE IF NOT EXISTS ammunition (id INTEGER PRIMARY KEY, item_id INTEGER," +
                " ranged_strength INTEGER, projectile_texture_id INTEGER)");
            stmt.execute("CREATE TABLE IF NOT EXISTS npc_drops (id INTEGER PRIMARY KEY, npc_id INTEGER, item_id INTEGER," +
                " rarity TEXT, min_amount INTEGER, max_amount INTEGER, weight INTEGER)");
            stmt.execute("CREATE TABLE IF NOT EXISTS fire_logs (id INTEGER PRIMARY KEY, item_id INTEGER, level_required INTEGER," +
                " experience INTEGER, burn_ticks INTEGER, fire_object_id INTEGER)");
            stmt.execute("CREATE TABLE IF NOT EXISTS spells (id INTEGER PRIMARY KEY, name TEXT, level_required INTEGER," +
                " experience INTEGER, max_hit INTEGER, attack_range INTEGER, projectile_texture_id INTEGER, rune_costs TEXT)");

            stmt.execute("CREATE TABLE IF NOT EXISTS regions (id INTEGER PRIMARY KEY, name TEXT, landscape_map_id TEXT," +
                " object_map_id TEXT, grid_x INTEGER, grid_y INTEGER, connected INTEGER, spawn_x INTEGER, spawn_y INTEGER)");
            stmt.execute("CREATE TABLE IF NOT EXISTS npc_spawns (id INTEGER PRIMARY KEY, region_id INTEGER, npc_id INTEGER," +
                " tile_x INTEGER, tile_y INTEGER, wander INTEGER, dialogue_id TEXT)");
            stmt.execute("CREATE TABLE IF NOT EXISTS shops (id INTEGER PRIMARY KEY, name TEXT, npc_id INTEGER," +
                " general_store INTEGER, stock TEXT)");

            addColumnIfMissing(conn, "items", "stackable", "INTEGER DEFAULT 0");
            addColumnIfMissing(conn, "items", "heal_amount", "INTEGER DEFAULT 0");
            addColumnIfMissing(conn, "objects", "size", "INTEGER DEFAULT 1");
            addColumnIfMissing(conn, "npcs", "respawn_ticks", "INTEGER DEFAULT 25");
            addColumnIfMissing(conn, "items", "req_skill", "TEXT DEFAULT ''");
            addColumnIfMissing(conn, "items", "req_level", "INTEGER DEFAULT 0");
            addColumnIfMissing(conn, "skill_recipes", "input_amount", "INTEGER DEFAULT 1");
            addColumnIfMissing(conn, "skill_recipes", "secondary_amount", "INTEGER DEFAULT 1");
            addColumnIfMissing(conn, "skill_recipes", "output_amount", "INTEGER DEFAULT 1");
            addColumnIfMissing(conn, "skill_recipes", "tool_item_id", "INTEGER DEFAULT -1");
        }
    }

    private void addColumnIfMissing(Connection conn, String table, String column, String type) throws SQLException {
        try (var pragma = conn.createStatement(); var rs = pragma.executeQuery("PRAGMA table_info(" + table + ")")) {
            while (rs.next()) {
                if (rs.getString("name").equalsIgnoreCase(column)) {
                    return;
                }
            }
        }
        try (var stmt = conn.createStatement()) {
            stmt.execute("ALTER TABLE " + table + " ADD COLUMN " + column + " " + type);
            log.info("Migrated cache table {}: added column {}", table, column);
        }
    }

    private <T> List<T> loadAll(String table, RowMapper<T> mapper) throws SQLException {
        var list = new ArrayList<T>();
        try (var conn = getConnection();
             var stmt = conn.createStatement();
             var rs = stmt.executeQuery("SELECT * FROM " + table + " ORDER BY id")) {
            while (rs.next()) {
                list.add(mapper.map(rs));
            }
        }
        return list;
    }

    /**
     * Replaces the whole table so rows removed in the editor do not linger in the cache.
     */
    private <T> void replaceAll(String table, String insertSql, List<T> rows, RowBinder<T> binder) throws SQLException {
        try (var conn = getConnection()) {
            conn.setAutoCommit(false);
            try (var delete = conn.createStatement(); var pstmt = conn.prepareStatement(insertSql)) {
                delete.execute("DELETE FROM " + table);
                for (var row : rows) {
                    binder.bind(pstmt, row);
                    pstmt.addBatch();
                }
                pstmt.executeBatch();
                conn.commit();
            }
            catch (SQLException e) {
                conn.rollback();
                throw e;
            }
        }
    }

    public List<SkillResourceDefinition> loadSkillResources() throws SQLException {
        return loadAll("skill_resources", rs -> {
            var def = new SkillResourceDefinition(rs.getInt("id"));
            def.setObjectId(rs.getInt("object_id"));
            def.setSkill(rs.getString("skill"));
            def.setLevelRequired(rs.getInt("level_required"));
            def.setExperience(rs.getInt("experience"));
            def.setProductItemId(rs.getInt("product_item_id"));
            def.setDepletionChance(rs.getInt("depletion_chance"));
            def.setRespawnTicks(rs.getInt("respawn_ticks"));
            def.setDepletedObjectId(rs.getInt("depleted_object_id"));
            return def;
        });
    }

    public void saveSkillResources(List<SkillResourceDefinition> resources) throws SQLException {
        replaceAll("skill_resources", "INSERT INTO skill_resources (id, object_id, skill, level_required, experience," +
            " product_item_id, depletion_chance, respawn_ticks, depleted_object_id) VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?)",
            resources, (ps, def) -> {
                ps.setInt(1, def.getId());
                ps.setInt(2, def.getObjectId());
                ps.setString(3, def.getSkill());
                ps.setInt(4, def.getLevelRequired());
                ps.setInt(5, def.getExperience());
                ps.setInt(6, def.getProductItemId());
                ps.setInt(7, def.getDepletionChance());
                ps.setInt(8, def.getRespawnTicks());
                ps.setInt(9, def.getDepletedObjectId());
            });
    }

    public List<SkillToolDefinition> loadSkillTools() throws SQLException {
        return loadAll("skill_tools", rs -> {
            var def = new SkillToolDefinition(rs.getInt("id"));
            def.setItemId(rs.getInt("item_id"));
            def.setSkill(rs.getString("skill"));
            def.setPower(rs.getInt("power"));
            def.setLevelRequired(rs.getInt("level_required"));
            return def;
        });
    }

    public void saveSkillTools(List<SkillToolDefinition> tools) throws SQLException {
        replaceAll("skill_tools", "INSERT INTO skill_tools (id, item_id, skill, power, level_required) VALUES (?, ?, ?, ?, ?)",
            tools, (ps, def) -> {
                ps.setInt(1, def.getId());
                ps.setInt(2, def.getItemId());
                ps.setString(3, def.getSkill());
                ps.setInt(4, def.getPower());
                ps.setInt(5, def.getLevelRequired());
            });
    }

    public List<SkillRecipeDefinition> loadSkillRecipes() throws SQLException {
        return loadAll("skill_recipes", rs -> {
            var def = new SkillRecipeDefinition(rs.getInt("id"));
            def.setSkill(rs.getString("skill"));
            def.setStationObjectId(rs.getInt("station_object_id"));
            def.setInputItemId(rs.getInt("input_item_id"));
            def.setSecondaryItemId(rs.getInt("secondary_item_id"));
            def.setOutputItemId(rs.getInt("output_item_id"));
            def.setFailItemId(rs.getInt("fail_item_id"));
            def.setLevelRequired(rs.getInt("level_required"));
            def.setExperience(rs.getInt("experience"));
            def.setNoFailLevel(rs.getInt("no_fail_level"));
            def.setInputAmount(rs.getInt("input_amount"));
            def.setSecondaryAmount(rs.getInt("secondary_amount"));
            def.setOutputAmount(rs.getInt("output_amount"));
            def.setToolItemId(rs.getInt("tool_item_id"));
            return def;
        });
    }

    public void saveSkillRecipes(List<SkillRecipeDefinition> recipes) throws SQLException {
        replaceAll("skill_recipes", "INSERT INTO skill_recipes (id, skill, station_object_id, input_item_id, secondary_item_id," +
            " output_item_id, fail_item_id, level_required, experience, no_fail_level, input_amount, secondary_amount," +
            " output_amount, tool_item_id) VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)",
            recipes, (ps, def) -> {
                ps.setInt(1, def.getId());
                ps.setString(2, def.getSkill());
                ps.setInt(3, def.getStationObjectId());
                ps.setInt(4, def.getInputItemId());
                ps.setInt(5, def.getSecondaryItemId());
                ps.setInt(6, def.getOutputItemId());
                ps.setInt(7, def.getFailItemId());
                ps.setInt(8, def.getLevelRequired());
                ps.setInt(9, def.getExperience());
                ps.setInt(10, def.getNoFailLevel());
                ps.setInt(11, def.getInputAmount());
                ps.setInt(12, def.getSecondaryAmount());
                ps.setInt(13, def.getOutputAmount());
                ps.setInt(14, def.getToolItemId());
            });
    }

    public List<NpcDropDefinition> loadNpcDrops() throws SQLException {
        return loadAll("npc_drops", rs -> {
            var def = new NpcDropDefinition(rs.getInt("id"));
            def.setNpcId(rs.getInt("npc_id"));
            def.setItemId(rs.getInt("item_id"));
            def.setRarity(rs.getString("rarity"));
            def.setMinAmount(rs.getInt("min_amount"));
            def.setMaxAmount(rs.getInt("max_amount"));
            def.setWeight(rs.getInt("weight"));
            return def;
        });
    }

    public void saveNpcDrops(List<NpcDropDefinition> drops) throws SQLException {
        replaceAll("npc_drops", "INSERT INTO npc_drops (id, npc_id, item_id, rarity, min_amount, max_amount, weight) VALUES (?, ?, ?, ?, ?, ?, ?)",
            drops, (ps, def) -> {
                ps.setInt(1, def.getId());
                ps.setInt(2, def.getNpcId());
                ps.setInt(3, def.getItemId());
                ps.setString(4, def.getRarity());
                ps.setInt(5, def.getMinAmount());
                ps.setInt(6, def.getMaxAmount());
                ps.setInt(7, def.getWeight());
            });
    }

    public List<RegionDefinition> loadRegions() throws SQLException {
        return loadAll("regions", rs -> {
            var def = new RegionDefinition(rs.getInt("id"));
            def.setName(rs.getString("name"));
            def.setLandscapeMapId(rs.getString("landscape_map_id"));
            def.setObjectMapId(rs.getString("object_map_id"));
            def.setGridX(rs.getInt("grid_x"));
            def.setGridY(rs.getInt("grid_y"));
            def.setConnected(rs.getInt("connected") == 1);
            def.setSpawnX(rs.getInt("spawn_x"));
            def.setSpawnY(rs.getInt("spawn_y"));
            return def;
        });
    }

    public void saveRegions(List<RegionDefinition> regions) throws SQLException {
        replaceAll("regions", "INSERT INTO regions (id, name, landscape_map_id, object_map_id, grid_x, grid_y, connected,"
                + " spawn_x, spawn_y) VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?)",
            regions, (ps, def) -> {
                ps.setInt(1, def.getId());
                ps.setString(2, def.getName());
                ps.setString(3, def.getLandscapeMapId());
                ps.setString(4, def.getObjectMapId());
                ps.setInt(5, def.getGridX());
                ps.setInt(6, def.getGridY());
                ps.setInt(7, def.isConnected() ? 1 : 0);
                ps.setInt(8, def.getSpawnX());
                ps.setInt(9, def.getSpawnY());
            });
    }

    public List<NpcSpawnDefinition> loadNpcSpawns() throws SQLException {
        return loadAll("npc_spawns", rs -> {
            var def = new NpcSpawnDefinition(rs.getInt("id"));
            def.setRegionId(rs.getInt("region_id"));
            def.setNpcId(rs.getInt("npc_id"));
            def.setTileX(rs.getInt("tile_x"));
            def.setTileY(rs.getInt("tile_y"));
            def.setWander(rs.getInt("wander") == 1);
            def.setDialogueId(rs.getString("dialogue_id"));
            return def;
        });
    }

    public void saveNpcSpawns(List<NpcSpawnDefinition> spawns) throws SQLException {
        replaceAll("npc_spawns", "INSERT INTO npc_spawns (id, region_id, npc_id, tile_x, tile_y, wander, dialogue_id)"
                + " VALUES (?, ?, ?, ?, ?, ?, ?)",
            spawns, (ps, def) -> {
                ps.setInt(1, def.getId());
                ps.setInt(2, def.getRegionId());
                ps.setInt(3, def.getNpcId());
                ps.setInt(4, def.getTileX());
                ps.setInt(5, def.getTileY());
                ps.setInt(6, def.isWander() ? 1 : 0);
                ps.setString(7, def.getDialogueId());
            });
    }

    public List<ShopDefinition> loadShops() throws SQLException {
        return loadAll("shops", rs -> {
            var def = new ShopDefinition(rs.getInt("id"));
            def.setName(rs.getString("name"));
            def.setNpcId(rs.getInt("npc_id"));
            def.setGeneralStore(rs.getInt("general_store") == 1);
            def.setStock(rs.getString("stock"));
            return def;
        });
    }

    public void saveShops(List<ShopDefinition> shops) throws SQLException {
        replaceAll("shops", "INSERT INTO shops (id, name, npc_id, general_store, stock) VALUES (?, ?, ?, ?, ?)",
            shops, (ps, def) -> {
                ps.setInt(1, def.getId());
                ps.setString(2, def.getName());
                ps.setInt(3, def.getNpcId());
                ps.setInt(4, def.isGeneralStore() ? 1 : 0);
                ps.setString(5, def.getStock());
            });
    }

    public List<FireLogDefinition> loadFireLogs() throws SQLException {
        return loadAll("fire_logs", rs -> {
            var def = new FireLogDefinition(rs.getInt("id"));
            def.setItemId(rs.getInt("item_id"));
            def.setLevelRequired(rs.getInt("level_required"));
            def.setExperience(rs.getInt("experience"));
            def.setBurnTicks(rs.getInt("burn_ticks"));
            def.setFireObjectId(rs.getInt("fire_object_id"));
            return def;
        });
    }

    public void saveFireLogs(List<FireLogDefinition> fireLogs) throws SQLException {
        replaceAll("fire_logs", "INSERT INTO fire_logs (id, item_id, level_required, experience, burn_ticks, fire_object_id) VALUES (?, ?, ?, ?, ?, ?)",
            fireLogs, (ps, def) -> {
                ps.setInt(1, def.getId());
                ps.setInt(2, def.getItemId());
                ps.setInt(3, def.getLevelRequired());
                ps.setInt(4, def.getExperience());
                ps.setInt(5, def.getBurnTicks());
                ps.setInt(6, def.getFireObjectId());
            });
    }

    public List<WeaponDefinition> loadWeapons() throws SQLException {
        return loadAll("weapons", rs -> {
            var def = new WeaponDefinition(rs.getInt("id"));
            def.setItemId(rs.getInt("item_id"));
            def.setCombatType(rs.getString("combat_type"));
            def.setAttackRange(rs.getInt("attack_range"));
            def.setRequiresAmmo(rs.getInt("requires_ammo") == 1);
            return def;
        });
    }

    public void saveWeapons(List<WeaponDefinition> weapons) throws SQLException {
        replaceAll("weapons", "INSERT INTO weapons (id, item_id, combat_type, attack_range, requires_ammo) VALUES (?, ?, ?, ?, ?)",
            weapons, (ps, def) -> {
                ps.setInt(1, def.getId());
                ps.setInt(2, def.getItemId());
                ps.setString(3, def.getCombatType());
                ps.setInt(4, def.getAttackRange());
                ps.setInt(5, def.isRequiresAmmo() ? 1 : 0);
            });
    }

    public List<AmmunitionDefinition> loadAmmunition() throws SQLException {
        return loadAll("ammunition", rs -> {
            var def = new AmmunitionDefinition(rs.getInt("id"));
            def.setItemId(rs.getInt("item_id"));
            def.setRangedStrength(rs.getInt("ranged_strength"));
            def.setProjectileTextureId(rs.getInt("projectile_texture_id"));
            return def;
        });
    }

    public void saveAmmunition(List<AmmunitionDefinition> ammunition) throws SQLException {
        replaceAll("ammunition", "INSERT INTO ammunition (id, item_id, ranged_strength, projectile_texture_id) VALUES (?, ?, ?, ?)",
            ammunition, (ps, def) -> {
                ps.setInt(1, def.getId());
                ps.setInt(2, def.getItemId());
                ps.setInt(3, def.getRangedStrength());
                ps.setInt(4, def.getProjectileTextureId());
            });
    }

    public List<SpellDefinition> loadSpells() throws SQLException {
        return loadAll("spells", rs -> {
            var def = new SpellDefinition(rs.getInt("id"));
            def.setName(rs.getString("name"));
            def.setLevelRequired(rs.getInt("level_required"));
            def.setExperience(rs.getInt("experience"));
            def.setMaxHit(rs.getInt("max_hit"));
            def.setAttackRange(rs.getInt("attack_range"));
            def.setProjectileTextureId(rs.getInt("projectile_texture_id"));
            def.setRuneCosts(rs.getString("rune_costs"));
            return def;
        });
    }

    public void saveSpells(List<SpellDefinition> spells) throws SQLException {
        replaceAll("spells", "INSERT INTO spells (id, name, level_required, experience, max_hit, attack_range," +
            " projectile_texture_id, rune_costs) VALUES (?, ?, ?, ?, ?, ?, ?, ?)",
            spells, (ps, def) -> {
                ps.setInt(1, def.getId());
                ps.setString(2, def.getName());
                ps.setInt(3, def.getLevelRequired());
                ps.setInt(4, def.getExperience());
                ps.setInt(5, def.getMaxHit());
                ps.setInt(6, def.getAttackRange());
                ps.setInt(7, def.getProjectileTextureId());
                ps.setString(8, def.getRuneCosts());
            });
    }
}
