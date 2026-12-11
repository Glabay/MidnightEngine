package dev.midnightcoder.cache.model;

import java.io.Serializable;

/**
 * @author Glabay | The Midnight Coder
 * @project MidnightRPG
 * @social Discord: Glabay
 * @website <a href="https://midnightcoder.dev">Midnight Coder</a>
 * @since 2026-12-11
 */
public class SkillResourceDefinition implements Serializable {
    private final int id;

    private int objectId = -1;
    private String skill = "MINING";
    private int levelRequired = 1;
    private int experience;
    private int productItemId = -1;
    /** Percent chance (0-100) that a successful gather depletes the resource; 0 never depletes. */
    private int depletionChance = 100;
    /** Game ticks (600ms each) before a depleted resource returns. */
    private int respawnTicks = 10;
    /** Object shown while depleted (e.g. a tree stump); -1 removes the object instead. */
    private int depletedObjectId = -1;

    public SkillResourceDefinition(int id) {
        this.id = id;
    }

    public int getId() {
        return id;
    }

    public int getObjectId() {
        return objectId;
    }

    public void setObjectId(int objectId) {
        this.objectId = objectId;
    }

    public String getSkill() {
        return skill;
    }

    public void setSkill(String skill) {
        this.skill = skill;
    }

    public int getLevelRequired() {
        return levelRequired;
    }

    public void setLevelRequired(int levelRequired) {
        this.levelRequired = levelRequired;
    }

    public int getExperience() {
        return experience;
    }

    public void setExperience(int experience) {
        this.experience = experience;
    }

    public int getProductItemId() {
        return productItemId;
    }

    public void setProductItemId(int productItemId) {
        this.productItemId = productItemId;
    }

    public int getDepletionChance() {
        return depletionChance;
    }

    public void setDepletionChance(int depletionChance) {
        this.depletionChance = depletionChance;
    }

    public int getRespawnTicks() {
        return respawnTicks;
    }

    public void setRespawnTicks(int respawnTicks) {
        this.respawnTicks = respawnTicks;
    }

    public int getDepletedObjectId() {
        return depletedObjectId;
    }

    public void setDepletedObjectId(int depletedObjectId) {
        this.depletedObjectId = depletedObjectId;
    }
}
