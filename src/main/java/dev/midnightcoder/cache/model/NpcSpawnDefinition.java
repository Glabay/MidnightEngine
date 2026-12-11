package dev.midnightcoder.cache.model;

import java.io.Serializable;

/**
 * Places an NPC in a region.
 *
 * @author Glabay | The Midnight Coder
 * @project MidnightRPG
 * @social Discord: Glabay
 * @website <a href="https://midnightcoder.dev">Midnight Coder</a>
 * @since 2026-12-11
 */
public class NpcSpawnDefinition implements Serializable {
    private final int id;

    private int regionId;
    private int npcId = -1;
    private int tileX;
    private int tileY;
    /** Whether the NPC strolls around its spawn point. */
    private boolean wander = true;
    /** The dialogue Talk-to starts for an NPC with no special behaviour; blank for none. */
    private String dialogueId = "";

    public NpcSpawnDefinition(int id) {
        this.id = id;
    }

    public int getId() {
        return id;
    }

    public int getRegionId() {
        return regionId;
    }

    public void setRegionId(int regionId) {
        this.regionId = regionId;
    }

    public int getNpcId() {
        return npcId;
    }

    public void setNpcId(int npcId) {
        this.npcId = npcId;
    }

    public int getTileX() {
        return tileX;
    }

    public void setTileX(int tileX) {
        this.tileX = tileX;
    }

    public int getTileY() {
        return tileY;
    }

    public void setTileY(int tileY) {
        this.tileY = tileY;
    }

    public boolean isWander() {
        return wander;
    }

    public void setWander(boolean wander) {
        this.wander = wander;
    }

    public String getDialogueId() {
        return dialogueId;
    }

    public void setDialogueId(String dialogueId) {
        this.dialogueId = dialogueId == null ? "" : dialogueId;
    }
}
