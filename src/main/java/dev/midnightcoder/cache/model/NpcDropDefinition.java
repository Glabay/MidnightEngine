package dev.midnightcoder.cache.model;

import java.io.Serializable;

/**
 * One possible drop from an NPC. All rows for an NPC together make up its drop table.
 *
 * @author Glabay | The Midnight Coder
 * @project MidnightRPG
 * @social Discord: Glabay
 * @website <a href="https://midnightcoder.dev">Midnight Coder</a>
 * @since 2026-12-11
 */
public class NpcDropDefinition implements Serializable {
    private final int id;

    private int npcId = -1;
    private int itemId = -1;
    /** ALWAYS, COMMON, UNCOMMON, RARE or ULTRA. ALWAYS drops are given on every kill. */
    private String rarity = "COMMON";
    private int minAmount = 1;
    private int maxAmount = 1;
    /** How likely this item is compared with the others of the same rarity. */
    private int weight = 1;

    public NpcDropDefinition(int id) {
        this.id = id;
    }

    public int getId() {
        return id;
    }

    public int getNpcId() {
        return npcId;
    }

    public void setNpcId(int npcId) {
        this.npcId = npcId;
    }

    public int getItemId() {
        return itemId;
    }

    public void setItemId(int itemId) {
        this.itemId = itemId;
    }

    public String getRarity() {
        return rarity;
    }

    public void setRarity(String rarity) {
        this.rarity = rarity;
    }

    public int getMinAmount() {
        return minAmount;
    }

    public void setMinAmount(int minAmount) {
        this.minAmount = minAmount;
    }

    public int getMaxAmount() {
        return maxAmount;
    }

    public void setMaxAmount(int maxAmount) {
        this.maxAmount = maxAmount;
    }

    public int getWeight() {
        return weight;
    }

    public void setWeight(int weight) {
        this.weight = weight;
    }
}
