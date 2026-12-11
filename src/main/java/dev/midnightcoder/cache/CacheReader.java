package dev.midnightcoder.cache;

import dev.midnightcoder.cache.model.*;
import dev.midnightcoder.engine.renderer.graphics.Texture;

import javax.imageio.ImageIO;
import java.awt.image.BufferedImage;
import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

/**
 * @author Glabay | Glabay-Studios
 * @project MidnightRPG
 * @social Discord: Glabay
 * @since 2026-05-13
 */
public class CacheReader {
    private static CacheReader instance;

    private final CacheManager cacheManager;
    private final Map<Integer, Texture> textureCache = new HashMap<>();
    private final Map<Integer, BufferedImage> textureImageCache = new HashMap<>();

    public static CacheReader getInstance() {
        if (instance == null) {
            instance = new CacheReader(new CacheManager());
            instance.load();
        }
        return instance;
    }

    public CacheReader(CacheManager cacheManager) {
        this.cacheManager = cacheManager;
    }

    public void load() {
        cacheManager.load();
    }

    public Optional<NPCDefinition> getNPCDefinition(int id) {
        return cacheManager.getNpcs().stream()
                .filter(def -> def.getId() == id)
                .findFirst();
    }

    public Optional<ItemDefinition> getItemDefinition(int id) {
        return cacheManager.getItems().stream()
                .filter(def -> def.getId() == id)
                .findFirst();
    }

    public Optional<ObjectDefinition> getObjectDefinition(int id) {
        return cacheManager.getObjects().stream()
                .filter(def -> def.getId() == id)
                .findFirst();
    }

    public Optional<AudioDefinition> getAudioDefinition(String name) {
        return cacheManager.getAudio().stream()
                .filter(def -> def.getName().equalsIgnoreCase(name))
                .findFirst();
    }

    public Optional<AudioDefinition> getAudioDefinition(int id) {
        return cacheManager.getAudio().stream()
                .filter(def -> def.getId() == id)
                .findFirst();
    }

    public Optional<DialogueDefinition> getDialogueDefinition(String dialogueId) {
        return cacheManager.getDialogues().stream()
                .filter(def -> def.getDialogueId().equalsIgnoreCase(dialogueId))
                .findFirst();
    }

    public Texture getTexture(int spriteId) {
        if (textureCache.containsKey(spriteId)) {
            return textureCache.get(spriteId);
        }

        return cacheManager.getSprites().stream()
                .filter(sprite -> sprite.getId() == spriteId)
                .findFirst()
                .map(sprite -> {
                    try {
                        if (sprite.getPngData() == null || sprite.getPngData().length == 0) {
                            throw new RuntimeException("Sprite data is empty for ID: " + spriteId);
                        }
                        BufferedImage image = ImageIO.read(new ByteArrayInputStream(sprite.getPngData()));
                        if (image == null) {
                            throw new RuntimeException("Failed to decode PNG data for sprite ID: " + spriteId);
                        }
                        Texture texture = new Texture(image);
                        textureCache.put(spriteId, texture);
                        return texture;
                    } catch (IOException e) {
                        throw new RuntimeException("Failed to load texture from sprite cache ID: " + spriteId, e);
                    }
                })
                .orElseThrow(() -> new IllegalArgumentException("Sprite not found in cache: " + spriteId));
    }

    public Optional<SkillResourceDefinition> getSkillResource(int objectId) {
        return cacheManager.getSkillResources().stream()
                .filter(def -> def.getObjectId() == objectId)
                .findFirst();
    }

    public List<SkillToolDefinition> getSkillTools(String skill) {
        return cacheManager.getSkillTools().stream()
                .filter(def -> def.getSkill().equalsIgnoreCase(skill))
                .toList();
    }

    /**
     * Recipes made anywhere (no station) of the given skill that use the item as an ingredient.
     */
    public List<SkillRecipeDefinition> getRecipesUsing(int itemId, String skill) {
        return cacheManager.getSkillRecipes().stream()
                .filter(def -> def.getStationObjectId() < 0 && def.getSkill().equalsIgnoreCase(skill))
                .filter(def -> def.getInputItemId() == itemId || def.getSecondaryItemId() == itemId)
                .toList();
    }

    public List<SkillRecipeDefinition> getSkillRecipesAt(int stationObjectId) {
        return cacheManager.getSkillRecipes().stream()
                .filter(def -> def.getStationObjectId() == stationObjectId)
                .toList();
    }

    public List<NpcDropDefinition> getNpcDrops() {
        return List.copyOf(cacheManager.getNpcDrops());
    }

    public Optional<FireLogDefinition> getFireLog(int itemId) {
        return cacheManager.getFireLogs().stream()
                .filter(def -> def.getItemId() == itemId)
                .findFirst();
    }

    public List<FireLogDefinition> getFireLogs() {
        return List.copyOf(cacheManager.getFireLogs());
    }

    public Optional<WeaponDefinition> getWeaponDefinition(int itemId) {
        return cacheManager.getWeapons().stream()
                .filter(def -> def.getItemId() == itemId)
                .findFirst();
    }

    public Optional<AmmunitionDefinition> getAmmunitionDefinition(int itemId) {
        return cacheManager.getAmmunition().stream()
                .filter(def -> def.getItemId() == itemId)
                .findFirst();
    }

    public List<RegionDefinition> getRegions() {
        return List.copyOf(cacheManager.getRegions());
    }

    public Optional<RegionDefinition> getRegion(int id) {
        return cacheManager.getRegions().stream().filter(def -> def.getId() == id).findFirst();
    }

    public List<NpcSpawnDefinition> getNpcSpawns(int regionId) {
        return cacheManager.getNpcSpawns().stream().filter(def -> def.getRegionId() == regionId).toList();
    }

    public List<ShopDefinition> getShops() {
        return List.copyOf(cacheManager.getShops());
    }

    public List<SpellDefinition> getSpells() {
        return List.copyOf(cacheManager.getSpells());
    }

    /**
     * Resolves a texture entry to its image, whether it points at a whole sprite or at one frame of a sprite sheet.
     */
    public BufferedImage getTextureImage(int textureId) {
        var cached = textureImageCache.get(textureId);
        if (cached != null) {
            return cached;
        }
        var texture = cacheManager.getTextures().stream()
                .filter(def -> def.getId() == textureId)
                .findFirst()
                .orElseThrow(() -> new IllegalArgumentException("Texture not found in cache: " + textureId));

        BufferedImage image;
        if (texture.getSpriteSheetId() < 0) {
            image = getTexture(texture.getSpriteId()).image();
        }
        else {
            var sheet = cacheManager.getSpriteSheets().stream()
                    .filter(def -> def.getId() == texture.getSpriteSheetId())
                    .findFirst()
                    .orElseThrow(() -> new IllegalArgumentException("Sprite sheet not found in cache: " + texture.getSpriteSheetId()));
            var frame = texture.getFrameIndex();
            image = getTexture(sheet.getSpriteId()).image().getSubimage(
                    (frame % sheet.getCols()) * sheet.getFrameWidth(),
                    (frame / sheet.getCols()) * sheet.getFrameHeight(),
                    sheet.getFrameWidth(),
                    sheet.getFrameHeight());
        }
        textureImageCache.put(textureId, image);
        return image;
    }

    public CacheManager getCacheManager() {
        return cacheManager;
    }
}
